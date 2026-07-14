package pe.edu.utp.sunat.analysis.dto;

import pe.edu.utp.sunat.analysis.domain.AnalysisStatus;
import pe.edu.utp.sunat.analysis.domain.RiskLevel;
import pe.edu.utp.sunat.analysis.domain.TaxAnalysis;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TaxAnalysisResponse(
        UUID analysisId,
        String ruc,
        String taxPeriod,
        int riskScore,
        RiskLevel riskLevel,
        AnalysisStatus status,
        List<DetectedIssueResponse> detectedIssues,
        String explanation,
        Instant createdAt
) {
    public static TaxAnalysisResponse from(TaxAnalysis analysis) {
        List<DetectedIssueResponse> issues = analysis.getDetectedIssues().stream()
                .map(DetectedIssueResponse::from)
                .toList();
        return new TaxAnalysisResponse(
                analysis.getPublicId(),
                analysis.getRuc(),
                analysis.getTaxPeriod(),
                analysis.getRiskScore(),
                analysis.getRiskLevel(),
                analysis.getStatus(),
                issues,
                analysis.getExplanation(),
                analysis.getCreatedAt()
        );
    }
}
