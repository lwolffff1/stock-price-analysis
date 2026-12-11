package stock_price_analyze.service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import stock_price_analyze.client.StockApiClient;
import stock_price_analyze.client.StockJsonParser;
import stock_price_analyze.model.StockPrice;
@Service
public class StockDataService {
    private final StockApiClient stockApiClient;
    private final StockJsonParser stockJsonParser;

    public StockDataService(StockApiClient stockApiClient, StockJsonParser stockJsonParser) {
        this.stockApiClient = stockApiClient;
        this.stockJsonParser = stockJsonParser;
    }
    @Cacheable("stockPrices")
    public List<StockPrice> getExternalStockPrices(String symbol) {
        System.out.println("Calling Alpha Vantage for: " + symbol);
        String jsonResponse = stockApiClient.fetchDailyStockData(symbol);
        return stockJsonParser.parseDailyStockPrices(jsonResponse);
    }
}
