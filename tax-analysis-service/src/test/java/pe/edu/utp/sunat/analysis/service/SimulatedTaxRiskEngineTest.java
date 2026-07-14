package pe.edu.utp.sunat.analysis.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.sunat.analysis.domain.RiskLevel;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas del motor de riesgo SIMULADO. Verifican la clasificacion en los
 * tres niveles de riesgo y que el score se mantiene en el rango 0-100.
 */
class SimulatedTaxRiskEngineTest {

    private final SimulatedTaxRiskEngine engine = new SimulatedTaxRiskEngine();

    @Test
    @DisplayName("Datos coherentes -> riesgo LOW y sin hallazgos")
    void shouldReturnLowRisk() {
        RiskAssessment result = engine.evaluate(
                new BigDecimal("10000.00"),  // ventas
                new BigDecimal("8000.00"),   // compras (ratio 0.8, sin hallazgo de margen)
                new BigDecimal("1700.00"),   // IGV cercano al esperado (1800)
                20,                          // comprobantes emitidos (<= 50)
                15);                         // comprobantes recibidos

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.LOW);
        assertThat(result.riskScore()).isBetween(0, 39);
        assertThat(result.detectedIssues()).isEmpty();
    }

    @Test
    @DisplayName("Indicadores moderados -> riesgo MEDIUM")
    void shouldReturnMediumRisk() {
        RiskAssessment result = engine.evaluate(
                new BigDecimal("10000.00"),  // ventas
                new BigDecimal("8000.00"),   // compras (sin hallazgo de margen)
                new BigDecimal("900.00"),    // IGV = 50% del esperado -> +25
                60,                          // >50 comprobantes con IGV bajo -> +20
                10);

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.MEDIUM);
        assertThat(result.riskScore()).isBetween(40, 69);
        assertThat(result.detectedIssues()).isNotEmpty();
    }

    @Test
    @DisplayName("Indicadores fuertes -> riesgo HIGH (caso del ejemplo)")
    void shouldReturnHighRisk() {
        RiskAssessment result = engine.evaluate(
                new BigDecimal("18000.00"),  // ventas
                new BigDecimal("9000.00"),   // compras (ratio 0.5 -> +15)
                new BigDecimal("450.00"),    // IGV muy bajo vs esperado 3240 -> +40
                85,                          // muchos comprobantes con IGV bajo -> +20
                42);

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(result.riskScore()).isBetween(70, 100);
        assertThat(result.detectedIssues())
                .anyMatch(issue -> issue.getCode().equals("SIM-IGV-001"));
    }

    @Test
    @DisplayName("El score nunca supera 100")
    void scoreShouldBeCappedAt100() {
        RiskAssessment result = engine.evaluate(
                new BigDecimal("100000.00"),
                new BigDecimal("0.00"),      // sin compras -> +25 margen
                new BigDecimal("0.00"),      // IGV cero -> +40
                500,                         // muchos comprobantes con IGV cero -> +20
                0);                          // compras 0 -> indicador 4 no aplica

        assertThat(result.riskScore()).isLessThanOrEqualTo(100);
        assertThat(result.riskLevel()).isEqualTo(RiskLevel.HIGH);
    }
}
