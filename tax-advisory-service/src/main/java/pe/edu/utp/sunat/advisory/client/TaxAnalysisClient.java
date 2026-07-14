package pe.edu.utp.sunat.advisory.client;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import pe.edu.utp.sunat.advisory.dto.TaxAnalysisView;
import pe.edu.utp.sunat.advisory.exception.AnalysisNotFoundException;
import pe.edu.utp.sunat.advisory.exception.AnalysisServiceUnavailableException;

@Component
public class TaxAnalysisClient {

    private static final Logger log = LoggerFactory.getLogger(TaxAnalysisClient.class);

    private final RestClient restClient;

    public TaxAnalysisClient(RestClient taxAnalysisRestClient) {
        this.restClient = taxAnalysisRestClient;
    }

    public TaxAnalysisView fetchAnalysis(UUID analysisId) {
        try {
            TaxAnalysisView view = restClient.get()
                    .uri("/api/v1/tax-analyses/{analysisId}", analysisId)
                    .retrieve()
                    .body(TaxAnalysisView.class);

            if (view == null || view.analysisId() == null) {
                throw new AnalysisServiceUnavailableException(
                        "El servicio de analisis devolvio una respuesta invalida.");
            }
            return view;

        } catch (HttpClientErrorException.NotFound ex) {
            throw new AnalysisNotFoundException(
                    "No se encontro el analisis con id " + analysisId + " en el servicio de analisis.");

        } catch (HttpClientErrorException ex) {
            log.warn("Respuesta 4xx inesperada del servicio de analisis: {}", ex.getStatusCode());
            throw new AnalysisServiceUnavailableException(
                    "El servicio de analisis respondio de forma inesperada.", ex);

        } catch (HttpServerErrorException ex) {
            log.warn("El servicio de analisis respondio 5xx: {}", ex.getStatusCode());
            throw new AnalysisServiceUnavailableException(
                    "El servicio de analisis presento un error interno.", ex);

        } catch (ResourceAccessException ex) {
            log.warn("No fue posible contactar al servicio de analisis: {}", ex.getMessage());
            throw new AnalysisServiceUnavailableException(
                    "El servicio de analisis tributario no se encuentra disponible temporalmente.", ex);
        }
    }
}
