interface StockSummaryProps {
  symbol: string;
  totalRecords: number;
  average: number | null;
  bestAverage: number | null;
}

function StockSummary({ symbol, totalRecords, average, bestAverage }: StockSummaryProps) {
  return (
    <section className ="result-section">
      <div className="summary-header">
        <h2 className="section-title">Stock Summary for {symbol}</h2>
        <p className="stock-meta">Total Records: {totalRecords}</p>
      </div>
    <div className="summary-grid">
      <div className="metric-card metric-green">
        <p className="metric-label">Average Price</p>
        <p className="metric-value">{average !== null ? `$${average.toFixed(2)}` : 'N/A'}</p>
      </div>
      <div className="metric-card metric-blue">
        <p className="metric-label">Best Average Price</p>
        <p className="metric-value">{bestAverage !== null ? `$${bestAverage.toFixed(2)}` : 'N/A'}</p>
      </div>
    </div>
      
    </section>
  );
}

export default StockSummary;