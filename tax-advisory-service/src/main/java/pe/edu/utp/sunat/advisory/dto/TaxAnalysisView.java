package pe.edu.utp.sunat.advisory.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TaxAnalysisView(
        UUID analysisId,
        String ruc,
        String taxPeriod,
        int riskScore,
        String riskLevel,
        String status,
        String explanation
) {
}
