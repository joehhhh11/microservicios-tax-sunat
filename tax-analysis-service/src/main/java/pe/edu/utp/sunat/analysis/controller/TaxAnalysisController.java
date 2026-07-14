package pe.edu.utp.sunat.analysis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import pe.edu.utp.sunat.analysis.dto.CreateTaxAnalysisRequest;
import pe.edu.utp.sunat.analysis.dto.PageResponse;
import pe.edu.utp.sunat.analysis.dto.TaxAnalysisResponse;
import pe.edu.utp.sunat.analysis.service.TaxAnalysisService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tax-analyses")
@Validated
@Tag(name = "Tax Analysis", description = "Analisis tributario simulado (POC academica).")
public class TaxAnalysisController {

    private final TaxAnalysisService service;

    public TaxAnalysisController(TaxAnalysisService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Crear un analisis tributario simulado",
            description = "Recibe informacion tributaria simulada, calcula un riskScore (0-100) "
                    + "y un riskLevel (LOW/MEDIUM/HIGH) mediante reglas demostrativas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Analisis creado correctamente."),
            @ApiResponse(responseCode = "400", description = "Datos de entrada invalidos.")
    })
    public ResponseEntity<TaxAnalysisResponse> create(@Valid @RequestBody CreateTaxAnalysisRequest request,
                                                      UriComponentsBuilder uriBuilder) {
        TaxAnalysisResponse response = service.createAnalysis(request);
        URI location = uriBuilder.path("/api/v1/tax-analyses/{id}")
                .buildAndExpand(response.analysisId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{analysisId}")
    @Operation(summary = "Obtener un analisis por su identificador publico (UUID)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Analisis encontrado."),
            @ApiResponse(responseCode = "404", description = "Analisis no encontrado.")
    })
    public ResponseEntity<TaxAnalysisResponse> getById(@PathVariable UUID analysisId) {
        return ResponseEntity.ok(service.getByPublicId(analysisId));
    }

    @GetMapping("/taxpayer/{ruc}")
    @Operation(summary = "Listar los analisis de un contribuyente (RUC), paginado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Listado paginado."))
    public ResponseEntity<PageResponse<TaxAnalysisResponse>> getByRuc(
            @PathVariable @Pattern(regexp = "\\d{11}", message = "El RUC debe contener exactamente 11 digitos.") String ruc,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.getByRuc(ruc, pageable));
    }

    @GetMapping
    @Operation(summary = "Listar todos los analisis, paginado")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Listado paginado."))
    public ResponseEntity<PageResponse<TaxAnalysisResponse>> getAll(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }
}
