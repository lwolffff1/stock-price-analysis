export interface StockPrice{
    date: string;
    price: number;
}

export interface AverageResponse{
    average: number;
    symbol: string;
    windowSize: number;
}

export interface BestAverageResponse{
    bestAverage: number;
    symbol: string;
    windowSize: number;
}

export interface SearchDateResponse{
    date: string;
    symbol: string;
    index: number;
    price: number;
}