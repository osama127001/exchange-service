# Currency Insights Service API

This document provides documentation for the Currency Insights Service API.

## Authentication

The API uses **Basic Authentication**. You must include an `Authorization` header with your requests, containing a base64-encoded string of `username:password`.

Two users are configured with the following roles:
- `user`: Standard access
- `admin`: Administrative access

## Headers

### `X-Correlation-ID`

All requests should include an `X-Correlation-ID` header. If one is not provided, a new one will be generated and included in the response headers. This ID is used for tracing requests through the system.

## Rate Limiting

The API is rate-limited to control the number of requests. If you exceed the limit, you will receive a `429 Too Many Requests` response.

---

## Endpoints

### 1. Get Supported Currencies

Returns a list of all supported currency codes that can be used as a base for other API calls.

- **Method:** `GET`
- **Path:** `/api/rates/supported`
- **Responses:**
  - `200 OK`: Successfully retrieved the list of supported currencies.

**Example Response:**

```json
[
    "USD",
    "EUR",
    "GBP",
    "JPY",
    "CHF",
    "CAD",
    "AUD",
    "NZD"
]
```

---

### 2. Get Latest Exchange Rates

Retrieves the latest exchange rates for a given base currency.

- **Method:** `GET`
- **Path:** `/api/rates/latest/{base}`
- **Path Parameters:**
  - `base` (string, required): The three-letter currency code (e.g., `USD`). Must be one of the supported currencies.
- **Responses:**
  - `200 OK`: Successfully retrieved the exchange rates.
  - `400 Bad Request`: If the `base` currency is not supported.

**Example Request:**

`GET /api/rates/latest/USD`

**Example Response:**

```json
{
    "rates": {
        "EUR": 0.92,
        "GBP": 0.79,
        "JPY": 157.3,
        ...
    }
}
```

---

### 3. Get Currency Insights

Provides analytical insights for a given base currency, including the top 3 strongest and weakest currencies, average exchange rate, volatility index, and a stability score.

- **Method:** `GET`
- **Path:** `/api/rates/latest/{base}/insights`
- **Path Parameters:**
  - `base` (string, required): The three-letter currency code (e.g., `USD`). Must be one of the supported currencies.
- **Responses:**
  - `200 OK`: Successfully generated and retrieved the insights.
  - `400 Bad Request`: If the `base` currency is not supported.

**Example Request:**

`GET /api/rates/latest/USD/insights`

**Example Response:**

```json
{
    "Top 3 Strongest Currencies": [...],
    "Top 3 Weakest Currencies": [...],
    "Average Exchange Rate": 1.2345,
    "Volatility Index": 0.0567,
    "Currency Stability Score": 94.33
}
```

---

### 4. Export Exchange Rates

Exports the latest exchange rates for a given base currency in a specified format (`csv`, `json`, or `txt`).

- **Method:** `GET`
- **Path:** `/api/rates/export/{base}/{format}`
- **Path Parameters:**
  - `base` (string, required): The three-letter currency code (e.g., `USD`). Must be one of the supported currencies.
  - `format` (string, required): The desired file format. Supported formats are `csv`, `json`, `txt`.
- **Responses:**
  - `200 OK`: Successfully generates and returns the file. The `Content-Disposition` header is set to trigger a download.
  - `400 Bad Request`: If the `base` currency or `format` is not supported.

**Example Request:**

`GET /api/rates/export/USD/csv`

**Example Response:**

The response will be a file download (e.g., `USD_rates.csv`).

**CSV Content:**
```csv
EUR,0.92
GBP,0.79
JPY,157.3
...
```
