package pe.edu.utp.sunat.analysis.service;

import org.springframework.stereotype.Component;
import pe.edu.utp.sunat.analysis.domain.DetectedIssue;
import pe.edu.utp.sunat.analysis.domain.IssueImpact;
import pe.edu.utp.sunat.analysis.domain.RiskLevel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class SimulatedTaxRiskEngine {

    private static final BigDecimal SIMULATED_IGV_RATE = new BigDecimal("0.18");

    private static final int MAX_SCORE = 100;
    private static final int HIGH_THRESHOLD = 70;
    private static final int MEDIUM_THRESHOLD = 40;

    public RiskAssessment evaluate(BigDecimal monthlySales,
                                   BigDecimal monthlyPurchases,
                                   BigDecimal declaredIgv,
                                   int issuedInvoices,
                                   int receivedInvoices) {

        List<DetectedIssue> issues = new ArrayList<>();
        int score = 0;

        score += evaluateLowIgvVsSales(monthlySales, declaredIgv, issues);
        score += evaluateSalesMuchHigherThanPurchases(monthlySales, monthlyPurchases, issues);
        score += evaluateManyInvoicesWithLowIgv(declaredIgv, issuedInvoices, issues);
        score += evaluatePurchasesWithoutReceivedInvoices(monthlyPurchases, receivedInvoices, issues);

        int finalScore = Math.min(score, MAX_SCORE);
        RiskLevel level = classify(finalScore);
        String explanation = buildExplanation(finalScore, level, issues.size());

        return new RiskAssessment(finalScore, level, explanation, issues);
    }

    private int evaluateLowIgvVsSales(BigDecimal monthlySales,
                                      BigDecimal declaredIgv,
                                      List<DetectedIssue> issues) {
        if (monthlySales.signum() <= 0) {
            return 0;
        }
        BigDecimal expectedIgv = monthlySales.multiply(SIMULATED_IGV_RATE);
        if (expectedIgv.signum() <= 0) {
            return 0;
        }
        BigDecimal ratio = declaredIgv.divide(expectedIgv, 4, RoundingMode.HALF_UP);

        if (ratio.compareTo(new BigDecimal("0.30")) < 0) {
            issues.add(new DetectedIssue(
                    "SIM-IGV-001",
                    "En la logica simulada de esta prueba de concepto se identifico un IGV declarado "
                            + "notablemente inferior al valor esperado de referencia frente a las ventas registradas.",
                    IssueImpact.HIGH));
            return 40;
        }
        if (ratio.compareTo(new BigDecimal("0.60")) < 0) {
            issues.add(new DetectedIssue(
                    "SIM-IGV-001",
                    "En la logica simulada de esta prueba de concepto se identifico un IGV declarado "
                            + "menor al valor esperado de referencia frente a las ventas registradas.",
                    IssueImpact.MEDIUM));
            return 25;
        }
        if (ratio.compareTo(new BigDecimal("0.85")) < 0) {
            issues.add(new DetectedIssue(
                    "SIM-IGV-001",
                    "En la logica simulada de esta prueba de concepto se observo una diferencia moderada "
                            + "entre el IGV declarado y el valor esperado de referencia.",
                    IssueImpact.LOW));
            return 10;
        }
        return 0;
    }

    private int evaluateSalesMuchHigherThanPurchases(BigDecimal monthlySales,
                                                     BigDecimal monthlyPurchases,
                                                     List<DetectedIssue> issues) {
        if (monthlySales.signum() <= 0) {
            return 0;
        }
        BigDecimal purchaseRatio = monthlyPurchases.divide(monthlySales, 4, RoundingMode.HALF_UP);

        if (purchaseRatio.compareTo(new BigDecimal("0.30")) < 0) {
            issues.add(new DetectedIssue(
                    "SIM-MARGIN-002",
                    "En la logica simulada de esta prueba de concepto las compras representan una "
                            + "proporcion muy baja frente a las ventas, lo que sugiere revisar la coherencia del periodo.",
                    IssueImpact.HIGH));
            return 25;
        }
        if (purchaseRatio.compareTo(new BigDecimal("0.55")) <= 0) {
            issues.add(new DetectedIssue(
                    "SIM-MARGIN-002",
                    "En la logica simulada de esta prueba de concepto las ventas son considerablemente "
                            + "mayores que las compras del periodo analizado.",
                    IssueImpact.MEDIUM));
            return 15;
        }
        return 0;
    }

    private int evaluateManyInvoicesWithLowIgv(BigDecimal declaredIgv,
                                               int issuedInvoices,
                                               List<DetectedIssue> issues) {
        if (issuedInvoices <= 50) {
            return 0;
        }
        BigDecimal igvPerInvoice = declaredIgv.divide(
                BigDecimal.valueOf(issuedInvoices), 4, RoundingMode.HALF_UP);

        if (igvPerInvoice.compareTo(new BigDecimal("20.00")) < 0) {
            issues.add(new DetectedIssue(
                    "SIM-DOC-003",
                    "En la logica simulada de esta prueba de concepto se identifico un numero alto de "
                            + "comprobantes emitidos frente a un IGV declarado reducido por comprobante.",
                    IssueImpact.MEDIUM));
            return 20;
        }
        return 0;
    }

    private int evaluatePurchasesWithoutReceivedInvoices(BigDecimal monthlyPurchases,
                                                         int receivedInvoices,
                                                         List<DetectedIssue> issues) {
        if (monthlyPurchases.signum() > 0 && receivedInvoices == 0) {
            issues.add(new DetectedIssue(
                    "SIM-DOC-004",
                    "En la logica simulada de esta prueba de concepto se registraron compras sin "
                            + "comprobantes recibidos asociados, lo que sugiere una revision de la informacion.",
                    IssueImpact.MEDIUM));
            return 20;
        }
        return 0;
    }

    private RiskLevel classify(int score) {
        if (score >= HIGH_THRESHOLD) {
            return RiskLevel.HIGH;
        }
        if (score >= MEDIUM_THRESHOLD) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }

    private String buildExplanation(int score, RiskLevel level, int issueCount) {
        String base = switch (level) {
            case HIGH -> "El nivel de riesgo ALTO fue determinado por indicadores simulados que requieren revision.";
            case MEDIUM -> "El nivel de riesgo MEDIO fue determinado por indicadores simulados que conviene revisar.";
            case LOW -> "El nivel de riesgo BAJO indica que los indicadores simulados no muestran hallazgos relevantes.";
        };
        return base + " Score simulado: " + score + "/100. Indicadores con hallazgo: " + issueCount + ". "
                + "Estos valores son demostrativos y no constituyen una evaluacion tributaria oficial.";
    }
}
