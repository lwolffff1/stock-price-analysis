package stock_price_analyze.exception;

public class ExternalApiTimeoutException extends ExternalApiException {
    public ExternalApiTimeoutException (String message, Throwable cause){
        super(message, cause);
    }
}
