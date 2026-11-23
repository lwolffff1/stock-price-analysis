package stock_price_analyze.dto;

public record SearchDateResponse(String symbol, String date, int index, double price) {
    
}
