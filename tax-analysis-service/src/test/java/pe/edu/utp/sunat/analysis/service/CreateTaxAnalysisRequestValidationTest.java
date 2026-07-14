package pe.edu.utp.sunat.analysis.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.sunat.analysis.dto.CreateTaxAnalysisRequest;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de Bean Validation sobre la peticion de creacion de analisis.
 */
class CreateTaxAnalysisRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    @DisplayName("Peticion valida -> sin violaciones")
    void validRequestHasNoViolations() {
        CreateTaxAnalysisRequest request = new CreateTaxAnalysisRequest(
                "20123456789", "2026-06",
                new BigDecimal("18000.00"), new BigDecimal("9000.00"),
                new BigDecimal("450.00"), 85, 42);

        Set<ConstraintViolation<CreateTaxAnalysisRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("RUC invalido y valores negativos -> violaciones detectadas")
    void invalidRequestHasViolations() {
        CreateTaxAnalysisRequest request = new CreateTaxAnalysisRequest(
                "123",              // RUC invalido (no tiene 11 digitos)
                "2026-13",          // periodo con mes invalido
                new BigDecimal("-5.00"),  // ventas negativas
                new BigDecimal("9000.00"),
                new BigDecimal("450.00"),
                -1,                 // comprobantes negativos
                42);

        Set<ConstraintViolation<CreateTaxAnalysisRequest>> violations = validator.validate(request);

        assertThat(violations).isNotEmpty();
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("ruc", "taxPeriod", "monthlySales", "issuedInvoices");
    }
}
