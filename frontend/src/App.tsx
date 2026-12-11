import { useState } from 'react'
import "./App.css";
import type {
  StockPrice,
  SearchDateResponse
} from './types/stock';
import {
  getStockPrices,
  getAverage,
  getBestAverage,
  searchDate as searchStockPriceByDate
} from './services/stockApi';
import './App.css'
import StockPriceList from './components/StockPriceList';
import StockSummary from './components/StockSummary';
import StockSearch from './components/StockSearch';
import StockPriceChart from "./components/StockPriceChart";
/* Đang ở bước sử dụng các thuật toán Java Backend để tính Average và BestAverage trực tiếp từ giao diện React
*/
function App() {
  /*k: số phiện giao dịch mà người dùng muốn phân tích
    setK: Function cập nhật k
    5: giá trị mặc định */
  const [k,setK] = useState<number>(5);

  const [searchDate, setSearchDate] = useState<string>("");
  const [searchResult, setSearchResult] =
  useState<SearchDateResponse | null>(null);
  const [isSearchingDate, setIsSearchingDate] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);

  const [average, setAverage] = useState<number | null>(null);
  const [bestAverage, setBestAverage] = useState<number | null>(null);
 /** Symbol: lưu những gì người dùng nhập
   * selectedSymbol: lưu những gì người dùng nhấn nút "Analyze"
   */
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [symbol, setSymbol] = useState("")
  const[selectedSymbol, setSelectedSymbol] = useState("")
  const [stockPrices, setStockPrices] = useState<StockPrice[]>([]);

  async function handleSearchDate() {
    
    setSearchError(null);
    setSearchResult(null);
    const validatedSymbol = symbol.trim().toUpperCase();
    if (validatedSymbol === "") {
      setSearchError("Please enter a stock symbol.");
      return;
    }
    if (searchDate === "") {
      setSearchError("Please select a date.");
      return;
    }
    setIsSearchingDate(true);
    try {
      const searchData = await searchStockPriceByDate(validatedSymbol, searchDate);
      setSearchResult(searchData);
    } catch (error) {
      setSearchError(
        error instanceof Error
          ? error.message
          : "An unknown error occurred"
      );
    } finally {
      setIsSearchingDate(false);
    }
  }
  // function xử lý khi người dùng nhấn nút "Analyze"
  async function handleAnalyze(){
    
    setError(null);
    setStockPrices([]);
    setSelectedSymbol("");
    setAverage(null);
    setBestAverage(null);
    if (!Number.isInteger(k) || k < 1) {
      setError("Window size must be a positive integer.");
      return;
    }
    //loại bỏ khoảng trắng ở đầu và cuối chuỗi ký tự
    const validatedSymbol = symbol.trim().toUpperCase();
    if (validatedSymbol === "") {
      setError("Please enter a stock symbol.");
      return;
    }
    setIsLoading(true);
    try {
      const data = await getStockPrices(validatedSymbol);
      if (k > data.length) {
        throw new Error(
          `Window size cannot exceed ${data.length} records.`
        );
      }
      console.log(data);
      
      const averageData= await getAverage(validatedSymbol, k);

  
      const bestAverageData= await getBestAverage(validatedSymbol, k);
       
      setStockPrices(data);
      setSelectedSymbol(validatedSymbol);
      setAverage(averageData.average);
      setBestAverage(bestAverageData.bestAverage); 

    } catch (error) {
        setError(
          error instanceof Error ? error.message : "An unknown error occurred"
        );
    } finally{
      setIsLoading(false);
    }
  }

  return (
    
    <div className="app">
      <header className="navbar">
        <div className="navbar-content">
          <div className="brand">
            <span className="brand-icon">📈</span>
            <span>StockScope</span>
          </div>

          <span className="nav-label">Dashboard</span>
        </div>
      </header>

    <main className="dashboard">
      <div className="page-header">
        <h1>Market Analysis</h1>
        <p>
          Explore historical stock prices
          and analyze stock performance.
        </p>
      </div>
      <StockSearch
        symbol={symbol}
        setSymbol={setSymbol}
        k={k}
        setK={setK}
        searchDate={searchDate}
        setSearchDate={setSearchDate}
        isLoading={isLoading || isSearchingDate}
        isSearchingDate={isSearchingDate}
        onAnalyze={handleAnalyze}
        onSearchDate={handleSearchDate}
      />
      {isLoading && <p>Loading...</p>}
      {isSearchingDate && <p>Searching for stock price on {searchDate}...</p>}
      {searchError && (
        <p role="alert" style={{ color: "red" }}>
          {searchError}
        </p>
      )}

    {searchResult !== null && (
          <section className="card search-result">

            <h2>Search by Date Result</h2>

            <p>
              Symbol: {searchResult.symbol}
            </p>

            <p>
              Date: {searchResult.date}
            </p>

            <p className="result-price">
              ${searchResult.price.toFixed(2)}
            </p>

            <p className="stock-meta">
              Record index: {searchResult.index}
            </p>

          </section>
        )}
      {error && <p role = "alert" style={{ color: "red" }}>{error}</p>}
      {selectedSymbol && (
        <div>
          <StockSummary
            symbol={selectedSymbol}
            totalRecords={stockPrices.length}
            average={average}
            bestAverage={bestAverage}
          />  
          
          <StockPriceChart
                stockPrices={stockPrices}
                symbol={selectedSymbol}
          />
          <StockPriceList stockPrices={stockPrices} />
        </div>
      )}
      </main> 
    </div>
    
  )
}

export default App
