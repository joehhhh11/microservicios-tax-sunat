package pe.edu.utp.sunat.analysis.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.sunat.analysis.domain.TaxAnalysis;
import pe.edu.utp.sunat.analysis.dto.CreateTaxAnalysisRequest;
import pe.edu.utp.sunat.analysis.dto.PageResponse;
import pe.edu.utp.sunat.analysis.dto.TaxAnalysisResponse;
import pe.edu.utp.sunat.analysis.exception.ResourceNotFoundException;
import pe.edu.utp.sunat.analysis.repository.TaxAnalysisRepository;

import java.util.UUID;

@Service
public class TaxAnalysisService {

    private final TaxAnalysisRepository repository;
    private final SimulatedTaxRiskEngine riskEngine;

    public TaxAnalysisService(TaxAnalysisRepository repository, SimulatedTaxRiskEngine riskEngine) {
        this.repository = repository;
        this.riskEngine = riskEngine;
    }

    @Transactional
    public TaxAnalysisResponse createAnalysis(CreateTaxAnalysisRequest request) {
        TaxAnalysis analysis = new TaxAnalysis(
                request.ruc(),
                request.taxPeriod(),
                request.monthlySales(),
                request.monthlyPurchases(),
                request.declaredIgv(),
                request.issuedInvoices(),
                request.receivedInvoices());

        RiskAssessment assessment = riskEngine.evaluate(
                request.monthlySales(),
                request.monthlyPurchases(),
                request.declaredIgv(),
                request.issuedInvoices(),
                request.receivedInvoices());

        assessment.detectedIssues().forEach(analysis::addDetectedIssue);
        analysis.applyRiskResult(
                assessment.riskScore(),
                assessment.riskLevel(),
                assessment.explanation());

        return TaxAnalysisResponse.from(repository.save(analysis));
    }

    @Transactional(readOnly = true)
    public TaxAnalysisResponse getByPublicId(UUID analysisId) {
        TaxAnalysis analysis = repository.findByPublicId(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontro el analisis con id " + analysisId + "."));
        return TaxAnalysisResponse.from(analysis);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaxAnalysisResponse> getByRuc(String ruc, Pageable pageable) {
        Page<TaxAnalysis> page = repository.findByRuc(ruc, pageable);
        return PageResponse.from(page, TaxAnalysisResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaxAnalysisResponse> getAll(Pageable pageable) {
        Page<TaxAnalysis> page = repository.findAll(pageable);
        return PageResponse.from(page, TaxAnalysisResponse::from);
    }
}
