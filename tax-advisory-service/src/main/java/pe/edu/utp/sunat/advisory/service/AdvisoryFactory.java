package pe.edu.utp.sunat.advisory.service;

import org.springframework.stereotype.Component;
import pe.edu.utp.sunat.advisory.domain.AlertSeverity;
import pe.edu.utp.sunat.advisory.domain.Recommendation;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;
import pe.edu.utp.sunat.advisory.dto.TaxAnalysisView;

import java.util.List;

@Component
public class AdvisoryFactory {

    public TaxAlert buildAlert(TaxAnalysisView analysis) {
        AlertSeverity severity = mapSeverity(analysis.riskLevel());
        String title = buildTitle(severity);
        String message = buildMessage(severity, analysis.riskScore());

        TaxAlert alert = new TaxAlert(
                analysis.analysisId(),
                analysis.ruc(),
                severity,
                title,
                message);

        buildRecommendations(severity).forEach(alert::addRecommendation);
        return alert;
    }

    private AlertSeverity mapSeverity(String riskLevel) {
        if (riskLevel == null) {
            return AlertSeverity.INFO;
        }
        return switch (riskLevel.toUpperCase()) {
            case "HIGH" -> AlertSeverity.CRITICAL;
            case "MEDIUM" -> AlertSeverity.WARNING;
            default -> AlertSeverity.INFO;
        };
    }

    private String buildTitle(AlertSeverity severity) {
        return switch (severity) {
            case CRITICAL -> "Revision preventiva recomendada";
            case WARNING -> "Revision sugerida antes de declarar";
            case INFO -> "Sin hallazgos relevantes";
        };
    }

    private String buildMessage(AlertSeverity severity, int riskScore) {
        String detail = switch (severity) {
            case CRITICAL -> "identifico un nivel de riesgo alto que requiere revision antes de continuar.";
            case WARNING -> "identifico un nivel de riesgo medio que conviene revisar antes de declarar.";
            case INFO -> "no identifico hallazgos relevantes para el periodo analizado.";
        };
        return "La logica simulada de la prueba de concepto " + detail
                + " (score simulado: " + riskScore + "/100). Esta alerta es demostrativa y no "
                + "constituye una evaluacion tributaria oficial.";
    }

    private List<Recommendation> buildRecommendations(AlertSeverity severity) {
        return switch (severity) {
            case CRITICAL -> List.of(
                    new Recommendation(1, "Revisar los comprobantes registrados para el periodo analizado."),
                    new Recommendation(2, "Verificar la coherencia entre ventas, compras e IGV declarado."),
                    new Recommendation(3, "Validar los datos ingresados antes de presentar una declaracion."));
            case WARNING -> List.of(
                    new Recommendation(1, "Revisar los indicadores simulados marcados en el analisis."),
                    new Recommendation(2, "Verificar los datos ingresados antes de presentar una declaracion."));
            case INFO -> List.of(
                    new Recommendation(1, "Mantener el registro ordenado de comprobantes del periodo."));
        };
    }
}
