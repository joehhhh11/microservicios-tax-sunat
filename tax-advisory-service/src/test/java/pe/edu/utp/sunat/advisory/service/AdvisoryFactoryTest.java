package pe.edu.utp.sunat.advisory.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.sunat.advisory.domain.AlertSeverity;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;
import pe.edu.utp.sunat.advisory.dto.TaxAnalysisView;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AdvisoryFactoryTest {

    private final AdvisoryFactory factory = new AdvisoryFactory();

    private TaxAnalysisView viewWithRiskLevel(String riskLevel, int riskScore) {
        return new TaxAnalysisView(
                UUID.randomUUID(), "20123456789", "2026-06",
                riskScore, riskLevel, "COMPLETED", "explicacion simulada");
    }

    @Test
    @DisplayName("riskLevel LOW -> alerta INFO")
    void lowRiskGeneratesInfoAlert() {
        TaxAlert alert = factory.buildAlert(viewWithRiskLevel("LOW", 10));

        assertThat(alert.getSeverity()).isEqualTo(AlertSeverity.INFO);
        assertThat(alert.getRecommendations()).isNotEmpty();
    }

    @Test
    @DisplayName("riskLevel MEDIUM -> alerta WARNING")
    void mediumRiskGeneratesWarningAlert() {
        TaxAlert alert = factory.buildAlert(viewWithRiskLevel("MEDIUM", 55));

        assertThat(alert.getSeverity()).isEqualTo(AlertSeverity.WARNING);
        assertThat(alert.getRecommendations()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("riskLevel HIGH -> alerta CRITICAL con varias recomendaciones")
    void highRiskGeneratesCriticalAlert() {
        TaxAlert alert = factory.buildAlert(viewWithRiskLevel("HIGH", 85));

        assertThat(alert.getSeverity()).isEqualTo(AlertSeverity.CRITICAL);
        assertThat(alert.getRecommendations()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(alert.getTitle()).isEqualTo("Revision preventiva recomendada");
    }
}
