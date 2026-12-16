package stock_price_analyze.client;

import java.net.SocketTimeoutException;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import stock_price_analyze.exception.ExternalApiException;
import stock_price_analyze.exception.ExternalApiTimeoutException;

@Component
public class StockApiClient {

    private final RestClient restClient;
    private final String apiKey;
    public StockApiClient(@Value("${STOCK_API_KEY}") String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "STOCK_API_KEY must be configured."
            );
        }
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder().baseUrl(
            "https://www.alphavantage.co" ).requestFactory(requestFactory).build();
        this.apiKey = apiKey;
    }

    public String fetchDailyStockData(String symbol) {

        try {
            String response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/query")
                    .queryParam("function", "TIME_SERIES_DAILY")
                    .queryParam("symbol", symbol)
                    .queryParam("apikey", apiKey)
                    .build())
                .retrieve()
                .body(String.class);

            if (response == null || response.isBlank()) {
                throw new ExternalApiException(
                    "Alpha Vantage returned an empty response"
                );
            }

            return response;

        }
        // Handle I/O Error when communicate with external API
        // Lost connection, DNS error, connection timeout, read timeout
        catch (ResourceAccessException ex){
            if (isTimeout(ex)){
                 throw new ExternalApiTimeoutException("Alpha vantage request timed out",
            ex);
            }
            throw new ExternalApiException(
            "Unable to connect to Alpha Vantage",
                ex
            );
        }
        //Handle HTTP response error from external API
        // 400 Bad Request, 403 Forbidden, 429 Too many Requests
        // 500 Internal Server Error, 503 Service Unavailable
        catch(RestClientResponseException ex){
            // We have information about HTTP Response -> have statusCode
            int statusCode = ex.getStatusCode().value();
            throw new ExternalApiException("Alpha Vantage returned HTTP status: "+ statusCode,
            ex);
        }
        catch (RestClientException ex){
            if(isTimeout(ex)){
                throw new ExternalApiTimeoutException("Alpha Vantage request timed out", ex);
            }
            throw new ExternalApiException("An unexpected error occurred while calling Alpha Vantage", ex);
        }
    }
    private boolean isTimeout(Throwable ex){
        Throwable cause = ex;
        while(cause != null){
            if(cause instanceof SocketTimeoutException){
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
