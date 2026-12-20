package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Dto.FarmerDto.CropPlannerResponse;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Service.GeminiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiServiceImpl implements GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiServiceImpl.class);
    private static final int MAX_TRANSIENT_RETRIES = 1;

    private final ObjectMapper objectMapper;
    private RestTemplate geminiRestTemplate;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.5-flash}")
    private String model;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String apiBaseUrl;

    @Value("${gemini.timeout.connect-ms:15000}")
    private int connectTimeoutMs;

    @Value("${gemini.timeout.read-ms:120000}")
    private int readTimeoutMs;

    @Value("${gemini.max-output-tokens:8192}")
    private int maxOutputTokens;

    public GeminiServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void initRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        this.geminiRestTemplate = new RestTemplate(factory);
        log.info("Gemini client initialized: model={}, apiBaseUrl={}, connectTimeoutMs={}, readTimeoutMs={}",
                model, apiBaseUrl, connectTimeoutMs, readTimeoutMs);
    }

    @Override
    public String generateText(String prompt) {
        return callGemini(prompt, false);
    }

    @Override
    public CropPlannerResponse generateCropPlan(String prompt) {
        String rawText = callGemini(prompt, true);
        String cleanedJson = stripMarkdownJsonFences(rawText);

        try {
            CropPlannerResponse response = objectMapper.readValue(cleanedJson, CropPlannerResponse.class);
            return sanitizeResponse(response);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini JSON response (exception={})", e.getClass().getSimpleName(), e);
            throw new CropPlannerException(
                    HttpStatus.BAD_GATEWAY,
                    "AI service returned an invalid JSON structure. Please try again.",
                    e
            );
        }
    }

    private String callGemini(String prompt, boolean expectJson) {
        if (apiKey == null || apiKey.isBlank() || apiKey.contains("${")) {
            throw new CropPlannerException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gemini API key is not configured on the server"
            );
        }

        String baseUrl = apiBaseUrl.endsWith("/")
                ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1)
                : apiBaseUrl;
        String url = baseUrl + "/" + model + ":generateContent";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(content));

        if (expectJson) {
            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("responseMimeType", "application/json");
            generationConfig.put("temperature", 0.3);
            generationConfig.put("maxOutputTokens", maxOutputTokens);
            requestBody.put("generationConfig", generationConfig);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        int attempt = 0;
        while (true) {
            attempt++;
            try {
                ResponseEntity<Map<String, Object>> response = geminiRestTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        entity,
                        new ParameterizedTypeReference<Map<String, Object>>() {}
                );
                return extractTextFromResponse(response.getBody());
            } catch (HttpClientErrorException ex) {
                throw handleHttpStatusException(ex, url);
            } catch (HttpServerErrorException ex) {
                int statusCode = ex.getStatusCode().value();
                if (attempt <= MAX_TRANSIENT_RETRIES && (statusCode == 503 || statusCode == 500)) {
                    log.warn("Transient Gemini server error (status={}) on attempt {}, retrying once...", statusCode, attempt);
                    sleepQuietly(1000L);
                    continue;
                }
                throw handleHttpStatusException(ex, url);
            } catch (ResourceAccessException ex) {
                log.error("Gemini API network/timeout error: exception={}, url={}, message={}",
                        ex.getClass().getSimpleName(), url, ex.getMessage(), ex);
                throw new CropPlannerException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Gemini API network or timeout error: " + ex.getMessage(),
                        ex
                );
            }
        }
    }

    private CropPlannerException handleHttpStatusException(HttpStatusCodeException ex, String url) {
        int upstreamStatus = ex.getStatusCode().value();
        String rawBody = ex.getResponseBodyAsString();
        String sanitizedBody = sanitizeBody(rawBody);
        GoogleApiError googleError = parseGoogleApiError(rawBody);

        log.error("Gemini API error: exception={}, upstreamStatus={}, googleStatus={}, googleMessage={}, url={}, body={}",
                ex.getClass().getSimpleName(),
                upstreamStatus,
                googleError.status(),
                googleError.message(),
                url,
                sanitizedBody,
                ex);

        String detail = googleError.message() != null && !googleError.message().isBlank()
                ? googleError.message()
                : "HTTP " + upstreamStatus;

        HttpStatus mappedStatus;
        String userMessage;

        switch (upstreamStatus) {
            case 400 -> {
                mappedStatus = HttpStatus.BAD_REQUEST;
                userMessage = "Invalid request to Gemini API (" + detail + ")";
            }
            case 401, 403 -> {
                mappedStatus = HttpStatus.valueOf(upstreamStatus);
                userMessage = "Gemini API authentication or permission error (" + detail + ")";
            }
            case 404 -> {
                mappedStatus = HttpStatus.NOT_FOUND;
                userMessage = "Gemini model or endpoint not found for model '" + model + "' (" + detail + ")";
            }
            case 429 -> {
                mappedStatus = HttpStatus.TOO_MANY_REQUESTS;
                userMessage = "Gemini API quota or rate limit exceeded (" + detail + ")";
            }
            case 500 -> {
                mappedStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                userMessage = "Gemini API internal error (" + detail + ")";
            }
            case 503 -> {
                mappedStatus = HttpStatus.SERVICE_UNAVAILABLE;
                userMessage = "Gemini API temporarily unavailable (" + detail + ")";
            }
            case 504 -> {
                mappedStatus = HttpStatus.GATEWAY_TIMEOUT;
                userMessage = "Gemini API gateway timeout (" + detail + ")";
            }
            default -> {
                mappedStatus = upstreamStatus >= 500 ? HttpStatus.BAD_GATEWAY : HttpStatus.BAD_REQUEST;
                userMessage = "Gemini API error (" + upstreamStatus + ": " + detail + ")";
            }
        }

        return new CropPlannerException(mappedStatus, userMessage, ex);
    }

    private GoogleApiError parseGoogleApiError(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            return new GoogleApiError(null, null);
        }
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode errorNode = root.path("error");
            if (!errorNode.isMissingNode() && errorNode.isObject()) {
                String status = errorNode.path("status").asText(null);
                String message = errorNode.path("message").asText(null);
                return new GoogleApiError(status, sanitizeBody(message));
            }
        } catch (Exception ignored) {
            // Fall back to sanitized raw body if not JSON
        }
        return new GoogleApiError(null, null);
    }

    private String sanitizeBody(String text) {
        if (text == null) {
            return null;
        }
        String sanitized = text;
        if (apiKey != null && !apiKey.isBlank()) {
            sanitized = sanitized.replace(apiKey, "***REDACTED***");
        }
        return sanitized.length() > 500 ? sanitized.substring(0, 500) + "..." : sanitized;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private String extractTextFromResponse(Map<String, Object> responseBody) {
        if (responseBody == null) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Empty response received from Gemini API");
        }

        Object candidatesObj = responseBody.get("candidates");
        if (!(candidatesObj instanceof List<?> candidates) || candidates.isEmpty()) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "No candidates generated by Gemini API");
        }

        Object firstCandidateObj = candidates.get(0);
        if (!(firstCandidateObj instanceof Map<?, ?> firstCandidate)) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Malformed candidate in Gemini API response");
        }

        Object contentObj = firstCandidate.get("content");
        if (!(contentObj instanceof Map<?, ?> contentMap)) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Missing content in Gemini API response");
        }

        Object partsObj = contentMap.get("parts");
        if (!(partsObj instanceof List<?> parts) || parts.isEmpty()) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Missing content parts in Gemini API response");
        }

        Object firstPartObj = parts.get(0);
        if (!(firstPartObj instanceof Map<?, ?> firstPart) || !(firstPart.get("text") instanceof String text) || text.isBlank()) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Empty text in Gemini API response");
        }

        return text;
    }

    private String stripMarkdownJsonFences(String rawText) {
        String trimmed = rawText.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private CropPlannerResponse sanitizeResponse(CropPlannerResponse response) {
        if (response == null) {
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "Parsed Gemini response was empty");
        }
        if (response.getConditionAnalysis() == null) {
            response.setConditionAnalysis(new CropPlannerResponse.ConditionAnalysis());
        } else {
            if (response.getConditionAnalysis().getMatchingConditions() == null) {
                response.getConditionAnalysis().setMatchingConditions(new ArrayList<>());
            }
            if (response.getConditionAnalysis().getMismatchingConditions() == null) {
                response.getConditionAnalysis().setMismatchingConditions(new ArrayList<>());
            }
            if (response.getConditionAnalysis().getPotentialRisks() == null) {
                response.getConditionAnalysis().setPotentialRisks(new ArrayList<>());
            }
        }
        if (response.getCultivationPlan() == null) {
            response.setCultivationPlan(new CropPlannerResponse.CultivationPlan());
        }
        if (response.getGrowthTimeline() == null) {
            response.setGrowthTimeline(new ArrayList<>());
        }
        if (response.getBudgetBreakdown() == null) {
            response.setBudgetBreakdown(new ArrayList<>());
        }
        if (response.getRiskManagement() == null) {
            response.setRiskManagement(new ArrayList<>());
        }
        if (response.getRecommendations() == null) {
            response.setRecommendations(new ArrayList<>());
        }
        if (response.getImportantPrecautions() == null) {
            response.setImportantPrecautions(new ArrayList<>());
        }
        return response;
    }

    private record GoogleApiError(String status, String message) {
    }
}
