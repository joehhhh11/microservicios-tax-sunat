package pe.edu.utp.sunat.advisory.dto;

import pe.edu.utp.sunat.advisory.domain.AlertSeverity;
import pe.edu.utp.sunat.advisory.domain.AlertStatus;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdvisoryResponse(
        UUID advisoryId,
        UUID analysisId,
        String ruc,
        AlertSeverity severity,
        String title,
        String message,
        List<RecommendationResponse> recommendations,
        AlertStatus status,
        Instant createdAt
) {
    public static AdvisoryResponse from(TaxAlert alert) {
        List<RecommendationResponse> recs = alert.getRecommendations().stream()
                .map(RecommendationResponse::from)
                .toList();
        return new AdvisoryResponse(
                alert.getPublicId(),
                alert.getAnalysisId(),
                alert.getRuc(),
                alert.getSeverity(),
                alert.getTitle(),
                alert.getMessage(),
                recs,
                alert.getStatus(),
                alert.getCreatedAt());
    }
}
