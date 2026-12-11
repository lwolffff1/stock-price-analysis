package stock_price_analyze.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import stock_price_analyze.exception.ExternalApiException;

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
        
        this.restClient = RestClient.create(
            "https://www.alphavantage.co" );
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

        } catch (RestClientException ex) {
            throw new ExternalApiException(
                "Unable to communicate with Alpha Vantage",
                ex
            );
        }
    }
}
