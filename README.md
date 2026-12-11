# StockScope

**Full-Stack Stock Price Analysis Dashboard**  
*A Java Spring Boot and React application for exploring historical stock prices, applying algorithms, and building a more reliable REST API.*

[Features](#features) · [Architecture](#architecture) · [Tech Stack](#tech-stack) · [Getting Started](#getting-started) · [API Reference](#api-reference) · [Testing](#testing) · [Roadmap](#roadmap)

## Overview

StockScope is a personal software engineering project built to practice **end-to-end web development** and apply backend engineering concepts to a real data source.

The application retrieves **historical daily closing prices** from the [Alpha Vantage API](https://www.alphavantage.co/), processes them in a Spring Boot backend, and presents the results in a React + TypeScript dashboard.

Beyond displaying stock prices, the project focuses on algorithmic data analysis, REST API design, external API integration, caching, input validation, error handling, rate limiting, and automated testing.

> **Project status:** Actively developed. The application currently runs locally; a public deployment is not available yet.

## Features

### User-facing dashboard

- **Stock symbol search:** Request historical daily prices for a selected stock symbol (for example, `IBM`).
- **Price visualization:** Display a line chart for the latest **30 trading sessions** using Recharts.
- **Stock summary:** Show available record count, a calculated average, and the highest average over a window of `k` consecutive records.
- **Search by date:** Retrieve the closing price for a specified trading date and its position in the dataset.
- **Recent prices:** Display the latest **five** price records in a table.
- **Responsive interface:** Component-based React UI with loading and error states.

### Backend engineering

- **RESTful endpoints:** Dedicated APIs for stock data retrieval and analysis results.
- **External API integration:** Alpha Vantage daily time-series data retrieved through Spring's `RestClient`.
- **JSON parsing and validation:** Convert external responses into typed Java model objects, including checks for invalid or missing data.
- **Algorithmic analysis:** Sliding Window, Binary Search, and Monotonic Stack implementations.
- **Caffeine caching:** Cache parsed stock price data for **10 minutes**, reducing repeated requests to the external provider.
- **Request validation and centralized error handling:** Validate input parameters and return structured HTTP error responses.
- **IP-based rate limiting:** Use Bucket4j's Token Bucket algorithm to restrict requests to selected stock endpoints and return **HTTP 429** with a `Retry-After` header when the limit is exceeded.
- **JUnit 5 tests:** Initial unit tests cover token exhaustion and independent buckets for different clients.

## Architecture

```mermaid
flowchart TD
    U[User / Browser] --> F[React + TypeScript Dashboard]
    F -->|HTTP GET requests| R[Spring Boot RateLimitFilter]
    R -->|Allowed requests| C[StockController]
    R -->|Limit exceeded| E[HTTP 429 + Retry-After]
    C --> S[StockService]
    S --> A[StockAnalyzer: Algorithms]
    S --> D[StockDataService]
    D --> K{Caffeine Cache}
    K -->|Cache hit| D
    K -->|Cache miss| X[StockApiClient / RestClient]
    X --> V[Alpha Vantage API]
    X --> P[StockJsonParser]
    P --> D
    D --> S
    S --> C
    C --> F
```

**Request lifecycle:** The frontend calls the backend, where selected requests are evaluated by the rate-limiting filter. The service layer uses cached stock data when available, otherwise retrieves and parses data from Alpha Vantage. Analysis methods calculate the requested results before returning JSON to the dashboard.

## Tech Stack

| Layer | Technologies |
| --- | --- |
| Frontend | React, TypeScript, Vite, Recharts, HTML, CSS |
| Backend | Java, Spring Boot 4.1.2, Spring MVC, Spring `RestClient` |
| Data integration | Alpha Vantage REST API, JSON parsing with Jackson |
| Performance | Caffeine Cache |
| Rate limiting | Bucket4j (Token Bucket algorithm) |
| Validation and errors | Jakarta Bean Validation, Spring `ProblemDetail` |
| Testing | JUnit 5, Maven test lifecycle, manual HTTP testing with curl |
| Tooling | Maven, npm, Git, GitHub, VS Code |

## Algorithmic Highlights

| Algorithm | Application | Complexity |
| --- | --- | --- |
| Sliding Window | Find the maximum average across every contiguous window of `k` stock prices | **O(n)** time |
| Binary Search | Find a date in the chronologically sorted price records | **O(log n)** time |
| Monotonic Stack | Find the index of the next strictly higher closing price for each record | **O(n)** time |

**Average calculation:** The current `/external-average` implementation computes the average of the **first `k` records in ascending date order**. The `/external-best-average` endpoint searches all consecutive windows of length `k` and returns the highest average. The two endpoints intentionally represent different calculations.

The next-higher-price algorithm is available as a backend endpoint but is **not yet displayed in the React dashboard**.

## Getting Started

### Prerequisites

- **JDK 17+** (the Maven project targets Java 17; development has also been performed with Java 25).
- **Apache Maven** installed and available in your terminal.
- **Node.js and npm** compatible with Vite 7 (for example, Node.js 22.12+).
- An **Alpha Vantage API key** from [alphavantage.co](https://www.alphavantage.co/support/#api-key).

### 1. Clone the repository

```bash
git clone https://github.com/lwolffff1/stock-price-analysis.git
cd stock-price-analysis
```

### 2. Configure the API key

The backend reads its key from the `STOCK_API_KEY` **environment variable**. Never commit your real key to Git.

**Windows PowerShell** — in the same terminal where you will run Spring Boot:

```powershell
$env:STOCK_API_KEY = "YOUR_ALPHA_VANTAGE_API_KEY"
```

**macOS / Linux:**

```bash
export STOCK_API_KEY="YOUR_ALPHA_VANTAGE_API_KEY"
```

### 3. Start the backend

From the repository root:

```bash
mvn spring-boot:run
```

Backend URL: **http://localhost:8080**

You can check that the server is running with:

```bash
curl "http://localhost:8080/api/hello"
```

### 4. Start the frontend

Open a **second terminal** in the repository root:

```bash
cd frontend
npm install
npm run dev
```

On Windows PowerShell, if `npm` is blocked by the execution policy, use `npm.cmd install` and `npm.cmd run dev` instead.

Frontend URL: **http://localhost:5173**

The current frontend API URLs and backend CORS setting assume these local ports. Start both applications to use the full dashboard.

### 5. Try it out

1. Open `http://localhost:5173` in your browser.
2. Enter a stock symbol such as `IBM`.
3. Set a positive window size (`k`), such as `5`.
4. Select **Analyze Stock** to view the summary, price chart, and recent prices.
5. Optionally select a date and use **Search by Date** to retrieve its closing price.

**Note:** Availability of stock data depends on Alpha Vantage's responses, supported symbols, and API usage limits. Data represents historical **daily** prices, not real-time intraday quotes.

## API Reference

The React dashboard uses these endpoints:

| Method | Endpoint | Query parameters | Description |
| --- | --- | --- | --- |
| `GET` | `/api/stocks/external-prices` | `symbol=IBM` | Return historical daily closing-price records |
| `GET` | `/api/stocks/external-average` | `symbol=IBM&k=5` | Calculate the average of the first `k` chronologically ordered records |
| `GET` | `/api/stocks/external-best-average` | `symbol=IBM&k=5` | Return the highest average among contiguous windows of `k` records |
| `GET` | `/api/stocks/external-search-date` | `symbol=IBM&date=YYYY-MM-DD` | Return the matching date, record index, and closing price |

An additional backend-only algorithm endpoint is available:

| Method | Endpoint | Query parameters | Description |
| --- | --- | --- | --- |
| `GET` | `/api/stocks/external-next-higher-price` | `symbol=IBM` | Return the next-higher-price indices calculated with a monotonic stack |

Example requests:

```bash
curl "http://localhost:8080/api/stocks/external-prices?symbol=IBM"
curl "http://localhost:8080/api/stocks/external-average?symbol=IBM&k=5"
curl "http://localhost:8080/api/stocks/external-best-average?symbol=IBM&k=5"
curl "http://localhost:8080/api/stocks/external-search-date?symbol=IBM&date=2026-12-04"
```

A successful average response has the shape:

```json
{
  "average": 123.45,
  "symbol": "IBM",
  "windowSize": 5
}
```

*The numeric value above is illustrative, not a live stock quote.*

## Caching and Rate Limiting

### Caffeine data cache

The `stockPrices` cache stores parsed price records per stock symbol using:

- **Expiration:** 10 minutes after writing.
- **Maximum entries:** 500.
- **Purpose:** Avoid repeating the same external API request while cached data is valid.

### Bucket4j request limiter

The current implementation uses one in-memory Token Bucket per remote client IP:

- **Bucket capacity:** 10 tokens.
- **Refill:** 10 tokens per minute, replenished gradually.
- **Cost:** 1 token per accepted request.
- **Scope:** `GET` endpoints whose paths begin with `/api/stocks/external-`.
- **When exhausted:** Return `429 Too Many Requests` and the `Retry-After` header.

```text
Client request
      |
      v
RateLimitFilter --> Bucket available? -- No --> HTTP 429 + Retry-After
                             |
                            Yes
                             |
                             v
                      Spring Controller
```

**Caching and rate limiting solve different problems:** Caching reduces outgoing calls to Alpha Vantage; rate limiting controls incoming HTTP traffic to the backend.

This is an **in-memory, single-instance implementation**, not a distributed limiter. The current limiter identifies clients using `request.getRemoteAddr()`, which requires additional care when deployed behind a reverse proxy. It also does not independently enforce Alpha Vantage's outbound API quota.

## Error Handling

The backend uses validation and a centralized `GlobalExceptionHandler` to return structured errors:

| Status | Example situation |
| --- | --- |
| `400 Bad Request` | Missing, invalid, or out-of-range request parameters |
| `404 Not Found` | Requested stock-price date is not present |
| `429 Too Many Requests` | Token Bucket limit exceeded |
| `502 Bad Gateway` | Failure while retrieving or parsing external API data |

These responses make failure cases easier to handle from the frontend and to inspect using HTTP tools.

## Testing

Run all Maven tests from the repository root:

```bash
mvn test
```

Run only the existing Rate Limit service tests:

```bash
mvn "-Dtest=RateLimitServiceTest" test
```

Current JUnit tests in `RateLimitServiceTest.java` verify:

1. A client can consume the initial 10 tokens, but an immediate additional request is rejected.
2. Different client identifiers use independent Token Buckets.

To build the frontend:

```bash
cd frontend
npm run build
```

**Manual rate-limit check:** Run the backend and send repeated requests with an invalid window size. A validated request returns `400` while tokens are available; subsequent requests return `429` when the bucket is empty. This avoids spending external API quota during the rate-limit test.

**Windows PowerShell:**

```powershell
1..20 | ForEach-Object {
    curl.exe -s -o NUL -w "%{http_code}`n" "http://localhost:8080/api/stocks/external-average?symbol=IBM&k=-1"
}
```

## Project Structure

```text
stock-price-analysis/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── StockSearch.tsx
│   │   │   ├── StockSummary.tsx
│   │   │   ├── StockPriceChart.tsx
│   │   │   └── StockPriceList.tsx
│   │   ├── services/stockApi.ts
│   │   ├── types/stock.ts
│   │   ├── App.tsx
│   │   └── App.css
│   └── package.json
├── src/
│   ├── main/java/stock_price_analyze/
│   │   ├── client/               # Alpha Vantage client and JSON parser
│   │   ├── config/               # Caffeine cache configuration
│   │   ├── controller/           # REST endpoints
│   │   ├── dto/                  # API response records
│   │   ├── exception/            # Centralized exception handling
│   │   ├── model/                # StockPrice model
│   │   ├── security/             # RateLimitFilter
│   │   └── service/              # Business logic, algorithms, caching, Bucket4j
│   └── test/java/stock_price_analyze/
│       └── service/RateLimitServiceTest.java
├── pom.xml
└── README.md
```

## Roadmap

- [x] Connect React frontend to Spring Boot REST APIs.
- [x] Integrate Alpha Vantage daily price data.
- [x] Implement analytical algorithms and dashboard visualizations.
- [x] Introduce Caffeine caching and request validation.
- [x] Add Bucket4j rate limiting and basic JUnit tests.
- [ ] Expand unit and integration test coverage (including MockMvc).
- [ ] Improve rate limiting for reverse-proxy and multi-instance deployments.
- [ ] Add independent protection for outbound Alpha Vantage API quotas.
- [ ] Add configuration management and CI checks.
- [ ] Deploy the application and publish a live demo.
- [ ] Add a dashboard screenshot and demo recording to this README.

## Motivation

This project was developed as a hands-on way to connect **Java backend development, full-stack application architecture, algorithms, and practical software engineering**. Each new feature addresses a concrete engineering concern: obtaining data, organizing code, improving efficiency, handling invalid requests, protecting resources, or verifying behavior with tests.

---

**Disclaimer:** StockScope is an educational software project. Its historical market data and calculations are for demonstration purposes and are not investment recommendations.
