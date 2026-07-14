package pe.edu.utp.sunat.analysis.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tax_analysis")
public class TaxAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId;

    @Column(nullable = false, length = 11)
    private String ruc;

    @Column(name = "tax_period", nullable = false, length = 7)
    private String taxPeriod;

    @Column(name = "monthly_sales", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlySales;

    @Column(name = "monthly_purchases", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyPurchases;

    @Column(name = "declared_igv", nullable = false, precision = 15, scale = 2)
    private BigDecimal declaredIgv;

    @Column(name = "issued_invoices", nullable = false)
    private int issuedInvoices;

    @Column(name = "received_invoices", nullable = false)
    private int receivedInvoices;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 10)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private AnalysisStatus status;

    @Column(nullable = false, length = 1000)
    private String explanation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetectedIssue> detectedIssues = new ArrayList<>();

    protected TaxAnalysis() {
    }

    public TaxAnalysis(String ruc,
                       String taxPeriod,
                       BigDecimal monthlySales,
                       BigDecimal monthlyPurchases,
                       BigDecimal declaredIgv,
                       int issuedInvoices,
                       int receivedInvoices) {
        this.publicId = UUID.randomUUID();
        this.ruc = ruc;
        this.taxPeriod = taxPeriod;
        this.monthlySales = monthlySales;
        this.monthlyPurchases = monthlyPurchases;
        this.declaredIgv = declaredIgv;
        this.issuedInvoices = issuedInvoices;
        this.receivedInvoices = receivedInvoices;
        this.status = AnalysisStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void addDetectedIssue(DetectedIssue issue) {
        issue.setAnalysis(this);
        this.detectedIssues.add(issue);
    }

    public void applyRiskResult(int riskScore, RiskLevel riskLevel, String explanation) {
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.explanation = explanation;
        this.status = AnalysisStatus.COMPLETED;
    }

    public Long getId() {
        return id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public String getRuc() {
        return ruc;
    }

    public String getTaxPeriod() {
        return taxPeriod;
    }

    public BigDecimal getMonthlySales() {
        return monthlySales;
    }

    public BigDecimal getMonthlyPurchases() {
        return monthlyPurchases;
    }

    public BigDecimal getDeclaredIgv() {
        return declaredIgv;
    }

    public int getIssuedInvoices() {
        return issuedInvoices;
    }

    public int getReceivedInvoices() {
        return receivedInvoices;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public String getExplanation() {
        return explanation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<DetectedIssue> getDetectedIssues() {
        return detectedIssues;
    }
}
