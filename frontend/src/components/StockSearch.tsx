interface StockSearchProps {
        symbol: string;
        setSymbol: (value: string) => void; // Function nhận 1 chuỗi và ko trả kết quả cần sửu dụng void
        k: number;
        setK: (value: number) => void;

        searchDate: string;
        setSearchDate: (value: string) => void;

        isLoading: boolean;
        isSearchingDate: boolean; 
        onAnalyze: () => void;
        onSearchDate: () => void;
}

function StockSearch({
    symbol,
    setSymbol,
    k,
    setK,
    searchDate,
    setSearchDate,
    isLoading,
    isSearchingDate,
    onAnalyze,  
    onSearchDate
}: StockSearchProps) {
    return (
        <section className="card">
        <div className="search-form">
            <div className ="form-group">   
                <label htmlFor ="stock-symbol">Stock Symbol:</label>      
                <input
                    id="stock-symbol"
                    className="form-input"
                    type="text"
                    placeholder="e.g. IBM, AAPL"
                    value={symbol}
                    onChange={(e) => setSymbol(e.target.value)}
                />
            </div>
            <div className="form-group">
                <label htmlFor="window-size">Window Size (k):</label>
                <input
                    id="window-size"
                    className="form-input"
                    type="number"
                    min ="1"
                    step="1"
                    placeholder="e.g. 5"
                    value={k}
                    onChange={(e) => setK(Number(e.target.value))}
                />
            </div>
            <div className="form-group">
                <label htmlFor="search-date">Search Date:</label>
                <input
                    id="search-date"
                    className="form-input"
                    type="date"
                    value={searchDate}
                    onChange={(e) => setSearchDate(e.target.value)}
                />
            </div>
            </div>
            
            <div className= "search-actions">

                <button
                type="button"
                className ="btn btn-primary"
            
                onClick={onAnalyze} disabled={isLoading}>
                    {isLoading ? "Analyzing..." : "Analyze Stock"}
                </button>
                <button type="button" className="btn btn-secondary" onClick={onSearchDate} disabled={isSearchingDate}>
                    {isSearchingDate ? "Searching..." : "Search by Date"}
                </button>
        </div>
    </section>
    )
}   
export default StockSearch;
