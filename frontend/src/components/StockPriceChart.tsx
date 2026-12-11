
import type { StockPrice } from "../types/stock";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer
} from "recharts";

interface StockPriceChartProps {
  stockPrices: StockPrice[];
  symbol: string;
}

function StockPriceChart({
  stockPrices,
  symbol
}: StockPriceChartProps) {

  // Sắp xếp ngày tăng dần và lấy 30 phiên gần nhất
  const chartData = [...stockPrices]
    .sort((a, b) => a.date.localeCompare(b.date))
    .slice(-30);

  return (
    <section className="card chart-section">

      <div className="chart-header">
        <h2 className="section-title">
          Stock Price History — {symbol}
        </h2>
        <p className="stock-meta">
          Last {chartData.length} trading sessions
        </p>
      </div>

      <div className="chart-wrapper">
        <ResponsiveContainer width="100%" height={320}>
          <LineChart
            data={chartData}
            margin={{
              top: 10,
              right: 20,
              left: 10,
              bottom: 0
            }}
          >
            <CartesianGrid
              strokeDasharray="3 3"
              stroke="#e2e8f0"
            />

            <XAxis
              dataKey="date"
              tickFormatter={(date: string) => date.slice(5)}
              minTickGap={30}
            />

            <YAxis
              domain={["auto", "auto"]}
              width={65}
              tickFormatter={(price: number) =>
                `$${price.toFixed(0)}`
              }
            />

            <Tooltip
              formatter={(value) =>
                typeof value === "number"
                  ? `$${value.toFixed(2)}`
                  : value
              }
            />

            <Line
              type="linear"
              dataKey="price"
              name="Closing Price"
              stroke="#07864d"
              strokeWidth={2.5}
              dot={false}
              activeDot={{ r: 5 }}
            />

          </LineChart>
        </ResponsiveContainer>
      </div>

    </section>
  );
}

export default StockPriceChart;
