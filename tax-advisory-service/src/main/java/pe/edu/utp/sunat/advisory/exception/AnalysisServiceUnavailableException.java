package pe.edu.utp.sunat.advisory.exception;

public class AnalysisServiceUnavailableException extends RuntimeException {

    public AnalysisServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public AnalysisServiceUnavailableException(String message) {
        super(message);
    }
}
