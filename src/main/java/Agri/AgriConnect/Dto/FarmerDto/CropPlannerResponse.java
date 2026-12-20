package Agri.AgriConnect.Dto.FarmerDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CropPlannerResponse {

    private String selectedCrop;
    private String overallSuitability;
    private String suitabilityExplanation;

    @Builder.Default
    private ConditionAnalysis conditionAnalysis = new ConditionAnalysis();

    @Builder.Default
    private CultivationPlan cultivationPlan = new CultivationPlan();

    @Builder.Default
    private List<GrowthStage> growthTimeline = new ArrayList<>();

    @Builder.Default
    private List<BudgetItem> budgetBreakdown = new ArrayList<>();

    @Builder.Default
    private List<String> riskManagement = new ArrayList<>();

    @Builder.Default
    private List<String> recommendations = new ArrayList<>();

    @Builder.Default
    private List<String> importantPrecautions = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ConditionAnalysis {

        @Builder.Default
        private List<String> matchingConditions = new ArrayList<>();

        @Builder.Default
        private List<String> mismatchingConditions = new ArrayList<>();

        @Builder.Default
        private List<String> potentialRisks = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CultivationPlan {
        private String preparation;
        private String landPreparation;
        private String sowing;
        private String fertilizerManagement;
        private String irrigationManagement;
        private String weedManagement;
        private String pestAndDiseaseManagement;
        private String harvesting;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GrowthStage {
        private String stage;
        private String timeframe;
        private String activities;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BudgetItem {
        private String category;
        private String estimatedCostInr;
        private String allocationNotes;
    }
}
