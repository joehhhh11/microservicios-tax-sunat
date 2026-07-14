package pe.edu.utp.sunat.advisory.dto;

import pe.edu.utp.sunat.advisory.domain.Recommendation;

public record RecommendationResponse(
        int priority,
        String description
) {
    public static RecommendationResponse from(Recommendation recommendation) {
        return new RecommendationResponse(recommendation.getPriority(), recommendation.getDescription());
    }
}
