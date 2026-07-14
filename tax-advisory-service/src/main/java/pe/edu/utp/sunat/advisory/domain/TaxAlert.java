package pe.edu.utp.sunat.advisory.domain;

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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tax_alert")
public class TaxAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId;

    @Column(name = "analysis_id", nullable = false)
    private UUID analysisId;

    @Column(nullable = false, length = 11)
    private String ruc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AlertSeverity severity;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AlertStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "advisory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Recommendation> recommendations = new ArrayList<>();

    protected TaxAlert() {
    }

    public TaxAlert(UUID analysisId,
                    String ruc,
                    AlertSeverity severity,
                    String title,
                    String message) {
        this.publicId = UUID.randomUUID();
        this.analysisId = analysisId;
        this.ruc = ruc;
        this.severity = severity;
        this.title = title;
        this.message = message;
        this.status = AlertStatus.PENDING_REVIEW;
        this.createdAt = Instant.now();
    }

    public void addRecommendation(Recommendation recommendation) {
        recommendation.setAdvisory(this);
        this.recommendations.add(recommendation);
    }

    public void changeStatus(AlertStatus newStatus) {
        this.status = newStatus;
    }

    public Long getId() {
        return id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public UUID getAnalysisId() {
        return analysisId;
    }

    public String getRuc() {
        return ruc;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<Recommendation> getRecommendations() {
        return recommendations;
    }
}
