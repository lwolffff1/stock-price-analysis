package stock_price_analyze.dto;

public record AverageResponse(double average, String symbol, int windowSize) {
    
}
