package pe.edu.utp.sunat.advisory.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import pe.edu.utp.sunat.advisory.dto.AdvisoryResponse;
import pe.edu.utp.sunat.advisory.dto.CreateAdvisoryRequest;
import pe.edu.utp.sunat.advisory.dto.PageResponse;
import pe.edu.utp.sunat.advisory.dto.UpdateStatusRequest;
import pe.edu.utp.sunat.advisory.service.TaxAdvisoryService;

@RestController
@RequestMapping("/api/v1/advisories")
@Validated
@Tag(name = "Tax Advisory", description = "Alertas y recomendaciones tributarias simuladas (POC academica).")
public class TaxAdvisoryController {

    private final TaxAdvisoryService service;

    public TaxAdvisoryController(TaxAdvisoryService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Generar una asesoria a partir de un analisis",
            description = "Recibe un analysisId, consulta por REST al tax-analysis-service, evalua el "
                    + "riesgo y genera una alerta con recomendaciones simuladas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Asesoria generada correctamente."),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos."),
            @ApiResponse(responseCode = "404", description = "El analisis referenciado no existe."),
            @ApiResponse(responseCode = "503", description = "El servicio de analisis no esta disponible.")
    })
    public ResponseEntity<AdvisoryResponse> create(@Valid @RequestBody CreateAdvisoryRequest request,
                                                   UriComponentsBuilder uriBuilder) {
        AdvisoryResponse response = service.createAdvisory(request);
        URI location = uriBuilder.path("/api/v1/advisories/{id}")
                .buildAndExpand(response.advisoryId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{advisoryId}")
    @Operation(summary = "Obtener una asesoria por su identificador publico (UUID)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asesoria encontrada."),
            @ApiResponse(responseCode = "404", description = "Asesoria no encontrada.")
    })
    public ResponseEntity<AdvisoryResponse> getById(@PathVariable UUID advisoryId) {
        return ResponseEntity.ok(service.getByPublicId(advisoryId));
    }

    @GetMapping("/taxpayer/{ruc}")
    @Operation(summary = "Listar las asesorias de un contribuyente (RUC), paginado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Listado paginado."))
    public ResponseEntity<PageResponse<AdvisoryResponse>> getByRuc(
            @PathVariable @Pattern(regexp = "\\d{11}", message = "El RUC debe contener exactamente 11 digitos.") String ruc,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.getByRuc(ruc, pageable));
    }

    @GetMapping
    @Operation(summary = "Listar todas las asesorias, paginado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Listado paginado."))
    public ResponseEntity<PageResponse<AdvisoryResponse>> getAll(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @PatchMapping("/{advisoryId}/status")
    @Operation(summary = "Cambiar el estado de una asesoria de forma validada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado."),
            @ApiResponse(responseCode = "400", description = "Estado invalido."),
            @ApiResponse(responseCode = "404", description = "Asesoria no encontrada.")
    })
    public ResponseEntity<AdvisoryResponse> updateStatus(@PathVariable UUID advisoryId,
                                                         @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(service.updateStatus(advisoryId, request.status()));
    }
}
