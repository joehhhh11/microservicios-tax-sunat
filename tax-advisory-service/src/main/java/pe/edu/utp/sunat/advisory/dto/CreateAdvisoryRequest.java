package pe.edu.utp.sunat.advisory.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateAdvisoryRequest(

        @NotNull(message = "El analysisId es obligatorio.")
        UUID analysisId
) {
}
