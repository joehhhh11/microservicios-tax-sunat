package pe.edu.utp.sunat.analysis.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        List<FieldValidationError> details,
        String path
) {
    public record FieldValidationError(String field, String message) {
    }

    public static ApiError of(int status, String error, String code, String message, String path) {
        return new ApiError(Instant.now(), status, error, code, message, null, path);
    }

    public static ApiError of(int status, String error, String code, String message,
                              List<FieldValidationError> details, String path) {
        return new ApiError(Instant.now(), status, error, code, message, details, path);
    }
}
