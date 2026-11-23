package stock_price_analyze.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import stock_price_analyze.client.StockApiClient;

import stock_price_analyze.data.CsvReader;
import stock_price_analyze.exception.StockNotFoundException;
import stock_price_analyze.model.StockPrice;


@Service // File Service có nhiệm vụ lấy dữ liệu từ Csv Reader và trả về dữ liệu cho Controller
public class StockService {
    private final StockAnalyzer stockAnalyzer;
    private final CsvReader csvReader;
    private final StockApiClient stockApiClient;
    private final StockDataService stockDataService;

    public StockService(StockAnalyzer stockAnalyzer, CsvReader csvReader, StockApiClient stockApiClient, StockDataService stockDataService) {
        this.stockAnalyzer = stockAnalyzer;
        this.csvReader = csvReader;
        this.stockApiClient = stockApiClient;
        this.stockDataService = stockDataService;
    }
    public List<StockPrice> getAllStocks() throws IOException {
        return csvReader.readCsv();
    }
    public double getBestAverage(int k) throws IOException {

        List<StockPrice> stockPrices = getAllStocks();
        return stockAnalyzer.bestAverage(stockPrices, k);
    }

    public double getPriceByDate(String date) throws IOException {
        List<StockPrice> stockPrices = getAllStocks();
        try {
            return stockAnalyzer.findPriceByDate(stockPrices, date);

        } catch (IllegalArgumentException ex) {
            throw new StockNotFoundException(
                "Stock price not found for date: " + date
            );
        }
    }

    public double getAverage(int k) throws IOException {
        List<StockPrice> stockPrices = getAllStocks();
        return stockAnalyzer.getAverage(stockPrices, k);
    }

    public int binarySearchDate(String targetDate) throws IOException {
        List<StockPrice> stockPrices = getAllStocks();
        
        return stockAnalyzer.binarySearchDate(stockPrices, targetDate);
    }
    public int[] getNextHigherPrice() throws IOException {
        List<StockPrice> stockPrices = getAllStocks();
        return stockAnalyzer.nextHigherPrice(stockPrices);
    }
    public String getLiveStockData(String symbol) {
        String validatedSymbol = validateAndFormatSymbol(symbol);
        return stockApiClient.fetchDailyStockData(validatedSymbol);
    }
    
    public List<StockPrice> getExternalStockPrices(String symbol) {
        String validatedSymbol = validateAndFormatSymbol(symbol);
        //1. Gọi StickApiClient để lấy dữ liệu JSON String từ API bên ngoài.
        //2. Gọi StockJsonParser để chuyển đổi dữ liệu JSON String thành danh sách các đối tượng StockPrice.
        return stockDataService.getExternalStockPrices(validatedSymbol);
    }
    public double getExternalBestAverage(String symbol, int k) {
        List<StockPrice> stockPrices = getExternalStockPrices(symbol);
        return stockAnalyzer.bestAverage(stockPrices, k);
    }
    public double getExternalAverage(String symbol, int k) {
        List<StockPrice> stockPrices = getExternalStockPrices(symbol);
        return stockAnalyzer.getAverage(stockPrices, k);
    }
    public int externalBinarySearchDate(String symbol, String targetDate) {
        try{
            LocalDate.parse(targetDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd.");
        }
        List<StockPrice> stockPrices = getExternalStockPrices(symbol);
        try {
            return stockAnalyzer.binarySearchDate(stockPrices, targetDate);
        } catch (IllegalArgumentException ex) {
            throw new StockNotFoundException(
                "Stock price not found for date: " + targetDate
            );
        }
    }

    public int[] getExternalNextHigherPrice(String symbol) {
        List<StockPrice> stockPrices = getExternalStockPrices(symbol);
        return stockAnalyzer.nextHigherPrice(stockPrices);
    }

    /* 
    Kiểm tra mã cổ phiếu ko được null, rỗng hoặc chứa khoảng trắng
    Loại bỏ khoảng trắng ở đầu và cuối, chuyển đổi thành chữ hoa
    */ 
    public String validateAndFormatSymbol(String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Stock symbol cannot be null or empty");
        }
        return symbol.trim().toUpperCase(Locale.ROOT);
    }   
}
