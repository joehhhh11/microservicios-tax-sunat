package pe.edu.utp.sunat.analysis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "detected_issue")
public class DetectedIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private IssueImpact impact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private TaxAnalysis analysis;

    protected DetectedIssue() {
    }

    public DetectedIssue(String code, String description, IssueImpact impact) {
        this.code = code;
        this.description = description;
        this.impact = impact;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public IssueImpact getImpact() {
        return impact;
    }

    public TaxAnalysis getAnalysis() {
        return analysis;
    }

    void setAnalysis(TaxAnalysis analysis) {
        this.analysis = analysis;
    }
}
