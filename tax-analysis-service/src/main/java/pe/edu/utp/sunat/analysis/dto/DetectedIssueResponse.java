package pe.edu.utp.sunat.analysis.dto;

import pe.edu.utp.sunat.analysis.domain.DetectedIssue;
import pe.edu.utp.sunat.analysis.domain.IssueImpact;

public record DetectedIssueResponse(
        String code,
        String description,
        IssueImpact impact
) {
    public static DetectedIssueResponse from(DetectedIssue issue) {
        return new DetectedIssueResponse(issue.getCode(), issue.getDescription(), issue.getImpact());
    }
}
