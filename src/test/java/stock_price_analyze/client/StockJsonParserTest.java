package stock_price_analyze.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import stock_price_analyze.exception.ExternalApiException;
import stock_price_analyze.model.StockPrice;
import tools.jackson.databind.json.JsonMapper;

public class StockJsonParserTest {
    @Test
    void shouldParseValidStockPrice(){
        StockJsonParser parser = new StockJsonParser(
            new JsonMapper()
        );

        String json = """
            {
              "Time Series (Daily)": {
                "2026-11-20": {
                  "4. close": "150.50"
                },
                "2026-11-19": {
                  "4. close": "148.20"
                }
              }
            }
            """;

        List<StockPrice> result =
            parser.parseDailyStockPrices(json);

        assertEquals(2, result.size());
        assertEquals("2026-11-19", result.get(0).getDate());
        assertEquals(148.20, result.get(0).getPrice(), 0.0001);
        assertEquals("2026-11-20", result.get(1).getDate());
        assertEquals(150.50, result.get(1).getPrice(), 0.0001);
    }
    
    @Test
    void shouldThrowExceptionForInvalidJson() {
        StockJsonParser parser = new StockJsonParser(
            new JsonMapper()
        );

        String invalidJson = """
            {
              "Time Series (Daily)": {
                "2026-11-20": {
                  "4. close": "150.50"
                },
                "2026-11-19": {
                  "4. close": "148.20"
                }
              }
            """;

        ExternalApiException exception = assertThrows(
          ExternalApiException.class,
          () -> parser.parseDailyStockPrices(invalidJson)
        );
        assertEquals("Failed to parse JSON response from Alpha Vantage", exception.getMessage());
    }


}
