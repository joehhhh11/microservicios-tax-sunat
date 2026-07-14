package pe.edu.utp.sunat.advisory.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.sunat.advisory.client.TaxAnalysisClient;
import pe.edu.utp.sunat.advisory.domain.AlertStatus;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;
import pe.edu.utp.sunat.advisory.dto.AdvisoryResponse;
import pe.edu.utp.sunat.advisory.dto.CreateAdvisoryRequest;
import pe.edu.utp.sunat.advisory.dto.PageResponse;
import pe.edu.utp.sunat.advisory.dto.TaxAnalysisView;
import pe.edu.utp.sunat.advisory.exception.ResourceNotFoundException;
import pe.edu.utp.sunat.advisory.repository.TaxAlertRepository;

import java.util.UUID;

@Service
public class TaxAdvisoryService {

    private final TaxAnalysisClient analysisClient;
    private final AdvisoryFactory advisoryFactory;
    private final TaxAlertRepository repository;

    public TaxAdvisoryService(TaxAnalysisClient analysisClient,
                              AdvisoryFactory advisoryFactory,
                              TaxAlertRepository repository) {
        this.analysisClient = analysisClient;
        this.advisoryFactory = advisoryFactory;
        this.repository = repository;
    }

    @Transactional
    public AdvisoryResponse createAdvisory(CreateAdvisoryRequest request) {
        TaxAnalysisView analysis = analysisClient.fetchAnalysis(request.analysisId());
        TaxAlert alert = advisoryFactory.buildAlert(analysis);
        return AdvisoryResponse.from(repository.save(alert));
    }

    @Transactional(readOnly = true)
    public AdvisoryResponse getByPublicId(UUID advisoryId) {
        return AdvisoryResponse.from(findByPublicIdOrThrow(advisoryId));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdvisoryResponse> getByRuc(String ruc, Pageable pageable) {
        Page<TaxAlert> page = repository.findByRuc(ruc, pageable);
        return PageResponse.from(page, AdvisoryResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdvisoryResponse> getAll(Pageable pageable) {
        Page<TaxAlert> page = repository.findAll(pageable);
        return PageResponse.from(page, AdvisoryResponse::from);
    }

    @Transactional
    public AdvisoryResponse updateStatus(UUID advisoryId, AlertStatus newStatus) {
        TaxAlert alert = findByPublicIdOrThrow(advisoryId);
        alert.changeStatus(newStatus);
        return AdvisoryResponse.from(repository.save(alert));
    }

    private TaxAlert findByPublicIdOrThrow(UUID advisoryId) {
        return repository.findByPublicId(advisoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontro la asesoria con id " + advisoryId + "."));
    }
}
