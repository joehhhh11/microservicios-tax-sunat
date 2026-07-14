package pe.edu.utp.sunat.analysis.service;

import java.util.List;

import pe.edu.utp.sunat.analysis.domain.DetectedIssue;
import pe.edu.utp.sunat.analysis.domain.RiskLevel;

public record RiskAssessment(
        int riskScore,
        RiskLevel riskLevel,
        String explanation,
        List<DetectedIssue> detectedIssues
) {
}
