package stock_price_analyze.client;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;


import org.springframework.stereotype.Component;

import stock_price_analyze.exception.ExternalApiException;
import stock_price_analyze.model.StockPrice;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component 
public class StockJsonParser {
    private final JsonMapper jsonMapper; 
    /*
    JsonMapper là đối tượng giúp đọc và chuyển đổi dữ liệu JSON
    -- JsonMapper là công cụ đọc Json --
    JsonNode là 1 nút trong cây JSON, có thể đại diện cho 1 object, array, chuỗi, số ... .
    -- Cấu trúc dữ liệu mà công cụ đó tạo ra để cta xử lý --
    
    */

    public StockJsonParser(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // Hàm này điều khiển quá trình chuyển đổi dữ liệu JSON thành danh sách các đối tượng StockPrice
    public List<StockPrice> parseDailyStockPrices(String json) {
        JsonNode root;
        try {
            root = jsonMapper.readTree(json);
        } catch (Exception e) {
            throw new ExternalApiException(
                "Failed to parse JSON response from Alpha Vantage",
                e
            );
        }
        JsonNode errorNode = root.path("Error Message");

        if (errorNode.isString()) {
            throw new ExternalApiException(
                "Alpha Vantage rejected the API request"
            );
        }

        JsonNode noteNode = root.path("Note");
        if (noteNode.isString()) {
            throw new ExternalApiException(
                "Alpha Vantage API limit reached: " + noteNode.asString()
            );
        }
        JsonNode informationNode = root.path("Information");
        if (informationNode.isString()) {
            throw new ExternalApiException(
                "Alpha Vantage API returned an information message: " + informationNode.asString()
            );
        }
        JsonNode timeSeriesNode = root.path("Time Series (Daily)");
        
        if(!timeSeriesNode.isObject()) {
            throw new ExternalApiException("Invalid JSON format: Time Series (Daily) not found");
        }

        
        List<StockPrice> stockPrices = new ArrayList<>();
        for (Map.Entry<String, JsonNode> entry : timeSeriesNode.properties()) {
            String date = entry.getKey();
            JsonNode dailyData = entry.getValue();
           
            JsonNode closeNode = dailyData.path("4. close");
            if(!closeNode.isString()) {
                throw new ExternalApiException("Missing or invalid closing price for date: " + date);
            }
            double close;
            try {
                close = Double.parseDouble(closeNode.asString());
            } catch (NumberFormatException e) {
                throw new ExternalApiException("Invalid closing price for date: " + date
                    , e
                );
            }
            if (!Double.isFinite(close) || close <= 0) {
                throw new ExternalApiException(
                    "Invalid closing price for date: " + date
                );
            }   
            StockPrice stockPrice = new StockPrice(date, close);
            stockPrices.add(stockPrice);
        }
        if (stockPrices.isEmpty()) {
            throw new ExternalApiException(
                "Alpha Vantage returned no stock prices"
            );
        }
        stockPrices.sort(
            Comparator.comparing(StockPrice::getDate)
        );
        return stockPrices;
    }

}
