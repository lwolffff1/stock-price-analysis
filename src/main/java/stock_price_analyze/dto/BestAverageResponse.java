package stock_price_analyze.dto;


public record BestAverageResponse(double bestAverage, String symbol, int windowSize) {}

