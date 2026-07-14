package pe.edu.utp.sunat.analysis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateTaxAnalysisRequest(

        @NotBlank(message = "El RUC es obligatorio.")
        @Pattern(regexp = "\\d{11}", message = "El RUC debe contener exactamente 11 digitos.")
        String ruc,

        @NotBlank(message = "El periodo tributario es obligatorio.")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "El periodo debe tener el formato YYYY-MM.")
        String taxPeriod,

        @NotNull(message = "Las ventas mensuales son obligatorias.")
        @DecimalMin(value = "0.0", message = "Las ventas mensuales no pueden ser negativas.")
        @Digits(integer = 13, fraction = 2, message = "Las ventas mensuales tienen un formato invalido.")
        BigDecimal monthlySales,

        @NotNull(message = "Las compras mensuales son obligatorias.")
        @DecimalMin(value = "0.0", message = "Las compras mensuales no pueden ser negativas.")
        @Digits(integer = 13, fraction = 2, message = "Las compras mensuales tienen un formato invalido.")
        BigDecimal monthlyPurchases,

        @NotNull(message = "El IGV declarado es obligatorio.")
        @DecimalMin(value = "0.0", message = "El IGV declarado no puede ser negativo.")
        @Digits(integer = 13, fraction = 2, message = "El IGV declarado tiene un formato invalido.")
        BigDecimal declaredIgv,

        @NotNull(message = "El numero de comprobantes emitidos es obligatorio.")
        @PositiveOrZero(message = "Los comprobantes emitidos deben ser cero o positivos.")
        Integer issuedInvoices,

        @NotNull(message = "El numero de comprobantes recibidos es obligatorio.")
        @PositiveOrZero(message = "Los comprobantes recibidos deben ser cero o positivos.")
        Integer receivedInvoices
) {
}
