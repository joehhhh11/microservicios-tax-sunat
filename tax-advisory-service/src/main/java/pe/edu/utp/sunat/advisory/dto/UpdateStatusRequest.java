package pe.edu.utp.sunat.advisory.dto;

import jakarta.validation.constraints.NotNull;
import pe.edu.utp.sunat.advisory.domain.AlertStatus;

public record UpdateStatusRequest(

        @NotNull(message = "El nuevo estado es obligatorio. Valores validos: PENDING_REVIEW, REVIEWED, DISMISSED.")
        AlertStatus status
) {
}
