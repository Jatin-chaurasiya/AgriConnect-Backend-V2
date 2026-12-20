package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Config.VillageApiConfig;
import Agri.AgriConnect.Dto.LgdDataDto.VillageDTO;
import Agri.AgriConnect.Dto.LgdDataDto.VillageResponseDTO;
import Agri.AgriConnect.Exception.CropPlannerException;
import Agri.AgriConnect.Service.VillageApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class VillageApiServiceImpl implements VillageApiService {

    private static final String RESOURCE_PATH = "/resource/c967fe8f-69c4-42df-8afc-8a2c98057437";

    private final RestTemplate villageRestTemplate;
    private final VillageApiConfig villageApiConfig;
    private final ObjectMapper objectMapper;

    public VillageApiServiceImpl(
            @Qualifier("villageRestTemplate") RestTemplate villageRestTemplate,
            VillageApiConfig villageApiConfig,
            ObjectMapper objectMapper) {
        this.villageRestTemplate = villageRestTemplate;
        this.villageApiConfig = villageApiConfig;
        this.objectMapper = objectMapper;
    }

    @Override
    public VillageResponseDTO fetchVillagesByStateName(
            Integer stateCode,
            String stateNameEnglish,
            int offset,
            int limit) {

        validateConfiguration();

        String baseUrl = villageApiConfig.getUrl().trim();
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String endpointUrl = baseUrl.endsWith(RESOURCE_PATH)
                ? baseUrl
                : baseUrl + RESOURCE_PATH;

        URI uri = UriComponentsBuilder.fromUriString(endpointUrl)
                .queryParam("api-key", villageApiConfig.getKey().trim())
                .queryParam("format", villageApiConfig.getFormat())
                .queryParam("offset", offset)
                .queryParam("limit", limit)
                .queryParam("filters[stateNameEnglish]", stateNameEnglish)
                .encode()
                .build()
                .toUri();

        try {
            ResponseEntity<String> response = villageRestTemplate.exchange(
                    uri,
                    HttpMethod.GET,
                    null,
                    String.class
            );

            String body = response.getBody();
            if (body == null || body.isBlank()) {
                throw new CropPlannerException(
                        HttpStatus.BAD_GATEWAY,
                        "Empty response received from external LGD Village API."
                );
            }

            return parseVillageResponse(body, stateCode, stateNameEnglish, offset, limit);

        } catch (HttpClientErrorException ex) {
            int status = ex.getStatusCode().value();
            log.error("LGD Village API client error: status={}", status);
            if (status == 400) {
                throw new CropPlannerException(HttpStatus.BAD_REQUEST, "Invalid request parameters for LGD Village API.");
            }
            if (status == 401 || status == 403) {
                throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "LGD Village API authentication or permission failed.");
            }
            throw new CropPlannerException(HttpStatus.BAD_GATEWAY, "LGD Village API error (HTTP " + status + ").");
        } catch (HttpServerErrorException ex) {
            log.error("LGD Village API server error: status={}", ex.getStatusCode().value());
            throw new CropPlannerException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "External LGD Village API is currently unavailable."
            );
        } catch (ResourceAccessException ex) {
            log.error("LGD Village API timeout or network error: {}", ex.getMessage());
            throw new CropPlannerException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "External LGD Village API timed out or could not be reached.",
                    ex
            );
        }
    }

    private void validateConfiguration() {
        String url = villageApiConfig.getUrl();
        String key = villageApiConfig.getKey();

        if (url == null || url.isBlank() || url.contains("${") || url.contains("your-api-base-url")) {
            throw new CropPlannerException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "LGD Village API base URL (LGD_VILLAGE_API_URL) is not configured."
            );
        }
        if (key == null || key.isBlank() || key.contains("${")) {
            throw new CropPlannerException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "LGD Village API key (LGD_VILLAGE_API_KEY) is not configured."
            );
        }
    }

    private VillageResponseDTO parseVillageResponse(
            String body,
            Integer stateCode,
            String stateNameEnglish,
            int offset,
            int limit) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode recordsNode;
            long total = 0L;
            int count = 0;

            if (root.isArray()) {
                recordsNode = root;
                total = root.size();
                count = root.size();
            } else if (root.isObject()) {
                recordsNode = root.has("records") ? root.path("records") : root.path("data");
                total = root.path("total").asLong(recordsNode.isArray() ? recordsNode.size() : 0L);
                count = root.path("count").asInt(recordsNode.isArray() ? recordsNode.size() : 0);
            } else {
                throw new CropPlannerException(
                        HttpStatus.BAD_GATEWAY,
                        "Unexpected JSON format returned by LGD Village API."
                );
            }

            List<VillageDTO> villages = new ArrayList<>();
            if (recordsNode != null && recordsNode.isArray()) {
                for (JsonNode item : recordsNode) {
                    villages.add(mapRecord(item));
                }
            }

            if (count == 0 && !villages.isEmpty()) {
                count = villages.size();
            }

            return VillageResponseDTO.builder()
                    .stateCode(stateCode)
                    .stateNameEnglish(stateNameEnglish)
                    .offset(offset)
                    .limit(limit)
                    .total(total)
                    .count(count)
                    .villages(villages)
                    .build();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse LGD Village API JSON response", e);
            throw new CropPlannerException(
                    HttpStatus.BAD_GATEWAY,
                    "Malformed JSON response received from LGD Village API.",
                    e
            );
        }
    }

    private VillageDTO mapRecord(JsonNode item) {
        return VillageDTO.builder()
                .villageCode(firstNonBlank(item, "villageCode", "village_code", "villagecode"))
                .villageNameEnglish(firstNonBlank(item, "villageNameEnglish", "village_name_english", "villagenameenglish"))
                .villageNameLocal(firstNonBlank(item, "villageNameLocal", "village_name_local", "villagenamelocal"))
                .subdistrictCode(firstNonBlank(item, "subdistrictCode", "subdistrict_code", "subdistrictcode"))
                .subdistrictNameEnglish(firstNonBlank(item, "subdistrictNameEnglish", "subdistrict_name_english", "subdistrictnameenglish"))
                .districtCode(firstNonBlank(item, "districtCode", "district_code", "districtcode"))
                .districtNameEnglish(firstNonBlank(item, "districtNameEnglish", "district_name_english", "districtnameenglish"))
                .stateCode(firstNonBlank(item, "stateCode", "state_code", "statecode"))
                .stateNameEnglish(firstNonBlank(item, "stateNameEnglish", "state_name_english", "statenameenglish"))
                .build();
    }

    private String firstNonBlank(JsonNode node, String... fieldNames) {
        for (String field : fieldNames) {
            if (node.hasNonNull(field)) {
                String value = node.get(field).asText("").trim();
                if (!value.isEmpty()) {
                    return value;
                }
            }
        }
        return null;
    }
}
