package stock_price_analyze.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import stock_price_analyze.dto.AverageResponse;
import stock_price_analyze.dto.BestAverageResponse;
import stock_price_analyze.dto.SearchDateResponse;
import stock_price_analyze.model.StockPrice;
import stock_price_analyze.service.StockService;
import stock_price_analyze.dto.NextHigherPriceIndexResponse;


@RestController
@CrossOrigin(origins = "http://localhost:5173")

public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/api/hello")
    public String hello() {
        return "Stock Price Analyzer API is running!";
    }
    @GetMapping("/api/stocks")
    public List<StockPrice> getAllStocks() throws IOException {
        return stockService.getAllStocks();
    }
    @GetMapping("/api/stocks/best-average")
    public double getBestAverage(@RequestParam int k) throws IOException {

        return stockService.getBestAverage(k);
    }
    @GetMapping ("/api/stocks/price-by-date")
    public double getPriceByDate(@RequestParam String date) throws IOException {
        return stockService.getPriceByDate( date);
    }

    @GetMapping("/api/stocks/average")
    public double getAverage(@RequestParam int k) throws IOException {
        return stockService.getAverage(k);
    }
    @GetMapping ("/api/stocks/search-date")
    public int getStockByDate(@RequestParam String date) throws IOException {
        return stockService.binarySearchDate(date);
    }
    @GetMapping ("/api/stocks/next-higher-price")
    public int[] getNextHigherPrice() throws IOException {
        return stockService.getNextHigherPrice();
    }
    @GetMapping("/api/stocks/external")
    public String getExternalStock(@RequestParam String symbol) {
        return stockService.getLiveStockData(symbol);
    }
    @GetMapping ("/api/stocks/external-prices")
    public List<StockPrice> getExternalStockPrices(@RequestParam String symbol) {
        return stockService.getExternalStockPrices(symbol);
    }

    @GetMapping ("/api/stocks/external-best-average")
    public BestAverageResponse getExternalBestAverageResponse(@RequestParam @NotBlank String symbol, @RequestParam @Min(1) int k) {
        double bestAverage = stockService.getExternalBestAverage(symbol, k);
        return new BestAverageResponse(bestAverage, symbol, k);
    }
    @GetMapping ("/api/stocks/external-average")
    public AverageResponse getExternalAverageResponse(@RequestParam @NotBlank String symbol, @RequestParam @Min(1) int k) {
        double average = stockService.getExternalAverage(symbol, k);
        return new AverageResponse(average, symbol, k);
    }
    @GetMapping ("/api/stocks/external-search-date")
    public SearchDateResponse getExternalSearchDateResponse(@RequestParam @NotBlank String symbol, @RequestParam @NotBlank String date) {
        int index = stockService.externalBinarySearchDate(symbol, date);
        List<StockPrice> stockPrices = stockService.getExternalStockPrices(symbol);
        double price = stockPrices.get(index).getPrice();
        return new SearchDateResponse(symbol, date, index, price);
    }
    @GetMapping ("/api/stocks/external-next-higher-price")
    public NextHigherPriceIndexResponse getExternalNextHigherPriceResponse(@RequestParam @NotBlank String symbol) {
        int[] nextHigherPrices = stockService.getExternalNextHigherPrice(symbol);
        return new NextHigherPriceIndexResponse(symbol, nextHigherPrices);
    }
}
