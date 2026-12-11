import type { StockPrice } from '../types/stock';

interface StockPriceListProps {
  stockPrices: StockPrice[];
}

function StockPriceList({ stockPrices }: StockPriceListProps) {
return (
    <section className="card price-section">
      <div className="price-header">
        <h2 className="section-title">Recent Stock Prices</h2>
        <p className="stock-meta">Latest 5 trading sessions</p>
      </div>

      <div className="table-wrapper">
        <table className="price-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Closing Price</th>
            </tr>
          </thead>

          <tbody>
            {stockPrices.slice(-5).reverse().map((stock) => (
              <tr key={stock.date}>
                <td>{stock.date}</td>
                <td>${stock.price.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

export default StockPriceList;