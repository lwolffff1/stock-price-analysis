import type {
  StockPrice,
  AverageResponse,
  BestAverageResponse,
  SearchDateResponse
} from "../types/stock";

export async function getStockPrices(symbol: string): Promise<StockPrice[]> {
  const response = await fetch( `http://localhost:8080/api/stocks/external-prices?symbol=${encodeURIComponent(symbol)}`);
  if (!response.ok) {
    throw new Error(`Request failed with status: ${response.status}`);
  }

    const data: StockPrice[] = await response.json();
    return data;
 }

 export async function getBestAverage(symbol: string, k: number): Promise<BestAverageResponse> {
  const response = await fetch(
     `http://localhost:8080/api/stocks/external-best-average?symbol=${encodeURIComponent(symbol)}&k=${k}`
  );
  if (!response.ok) {
    throw new Error(`Request failed with status: ${response.status}`);
  }
  const data: BestAverageResponse = await response.json();
  return data;
 }

 export async function getAverage(symbol: string, k: number): Promise<AverageResponse> {
  const response = await fetch(
    `http://localhost:8080/api/stocks/external-average?symbol=${encodeURIComponent(symbol)}&k=${k}`
  );
  if (!response.ok) {
    throw new Error(`Request failed with status: ${response.status}`);
  }
  const data: AverageResponse = await response.json();
  return data;
 }

 export async function searchDate(symbol: string, date: string): Promise<SearchDateResponse> {
  const response = await fetch(
    `http://localhost:8080/api/stocks/external-search-date?symbol=${encodeURIComponent(symbol)}&date=${encodeURIComponent(date)}`
  ); 
  if (!response.ok) {
    throw new Error(`Request failed with status: ${response.status}`);
  } 
  const data: SearchDateResponse = await response.json();
  return data;
 }
