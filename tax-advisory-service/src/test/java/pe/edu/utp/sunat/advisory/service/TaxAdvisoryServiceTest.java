package pe.edu.utp.sunat.advisory.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.utp.sunat.advisory.client.TaxAnalysisClient;
import pe.edu.utp.sunat.advisory.domain.AlertSeverity;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;
import pe.edu.utp.sunat.advisory.dto.AdvisoryResponse;
import pe.edu.utp.sunat.advisory.dto.CreateAdvisoryRequest;
import pe.edu.utp.sunat.advisory.dto.TaxAnalysisView;
import pe.edu.utp.sunat.advisory.exception.AnalysisServiceUnavailableException;
import pe.edu.utp.sunat.advisory.repository.TaxAlertRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxAdvisoryServiceTest {

    @Mock
    private TaxAnalysisClient analysisClient;

    @Mock
    private TaxAlertRepository repository;

    private final AdvisoryFactory advisoryFactory = new AdvisoryFactory();

    private TaxAdvisoryService buildService() {
        return new TaxAdvisoryService(analysisClient, advisoryFactory, repository);
    }

    @Test
    @DisplayName("Analisis HIGH -> genera y persiste una alerta CRITICAL")
    void createsCriticalAdvisoryFromHighRiskAnalysis() {
        UUID analysisId = UUID.randomUUID();
        TaxAnalysisView view = new TaxAnalysisView(
                analysisId, "20123456789", "2026-06", 85, "HIGH", "COMPLETED", "explicacion");
        when(analysisClient.fetchAnalysis(analysisId)).thenReturn(view);
        when(repository.save(any(TaxAlert.class))).thenAnswer(inv -> inv.getArgument(0));

        TaxAdvisoryService service = buildService();
        AdvisoryResponse response = service.createAdvisory(new CreateAdvisoryRequest(analysisId));

        assertThat(response.severity()).isEqualTo(AlertSeverity.CRITICAL);
        assertThat(response.analysisId()).isEqualTo(analysisId);
        verify(repository).save(any(TaxAlert.class));
    }

    @Test
    @DisplayName("tax-analysis-service caido -> propaga 503 y no persiste nada")
    void propagatesUnavailableWhenAnalysisServiceIsDown() {
        UUID analysisId = UUID.randomUUID();
        when(analysisClient.fetchAnalysis(analysisId))
                .thenThrow(new AnalysisServiceUnavailableException(
                        "El servicio de analisis tributario no se encuentra disponible temporalmente."));

        TaxAdvisoryService service = buildService();

        assertThatThrownBy(() -> service.createAdvisory(new CreateAdvisoryRequest(analysisId)))
                .isInstanceOf(AnalysisServiceUnavailableException.class);
        verify(repository, never()).save(any(TaxAlert.class));
    }
}
