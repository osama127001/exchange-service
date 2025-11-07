# Currency Insights Service

This service provides real-time and historical exchange rate data, along with analytical insights into currency performance.

## Features

- **Real-time Exchange Rates**: Get the latest currency exchange rates.
- **Currency Conversion**: Convert amounts between different currencies.
- **Historical Data**: Access historical exchange rate data.
- **Analytical Insights**: Gain insights into currency stability, volatility, and performance.
- **Export Data**: Export exchange rate data in JSON and CSV formats.
- **Secure**: Protected by Basic Authentication.
- **Cloud-Ready**: Can be deployed as a Docker container.

## How to Run using Docker
To Build and Run the service using docker, navigate to the project directory and run the command given below.

    docker build -t my-springboot-app . && docker run -p 8080:8080 my-springboot-app

## API Documentation

For detailed information about the API endpoints, see [API_DOC.md](API_DOC.md).

## 1. Authentication

This service uses **Basic Authentication** for security. It is a simple and effective way to protect the API without the complexity of session management or JWT tokens, which is suitable for a backend service that primarily communicates with an external API.

For simplicity, the authentication mechanism is configured with two in-memory users:
- `user`: Standard access
- `admin`: Administrative access

You must include an `Authorization` header with your requests, containing a base64-encoded string of `username:password`.

## 2. JSON & CSV Support to Export

The service allows you to export exchange rate data in both **JSON** and **CSV** formats. This is useful for integrating with other systems or for manual analysis. The `/api/rates/export/{base}/{format}` endpoint allows you to specify the desired format.

## 3. Error Handling

The application has a global exception handling mechanism to ensure that all errors are caught and returned in a consistent format. Custom exceptions like `BadRequestException` and `ResourceNotFoundException` are used to provide specific error details.

## 4. Caching

To improve performance and reduce the number of calls to the external API, the service uses a **Caffeine-based cache**. Exchange rate data is cached for a short period, so subsequent requests for the same data can be served from the cache.

## 5. Cloud Ready (Dockerfile)

The service is designed to be cloud-ready and includes a `Dockerfile` for easy containerization. This allows you to build and deploy the service in any environment that supports Docker.

## 6. Rate Limiting

To prevent abuse and ensure fair usage, the API is rate-limited. Each user is allowed **2 requests per minute**. If you exceed this limit, you will receive a `429 Too Many Requests` response.

## 7. Insights API

The `CurrencyInsightsService` provides an `/api/rates/latest/{base}/insights` endpoint that offers valuable analytical insights, including:
- Top 3 strongest and weakest currencies
- Average exchange rate
- Volatility index
- Currency stability score

## 8. Logging

The service uses a **Correlation ID** for logging, which is attached to every request. This allows you to trace a request as it flows through the system, making it easier to debug issues. If a correlation ID is not provided in the request, a new one is generated.

## 9. Unit Testing

The project includes a suite of unit tests to ensure that the code is working as expected. The tests are written using JUnit and Mockito and can be found in the `src/test` directory.

## 10. Layered Architecture

The application follows a layered architecture, which separates concerns and makes the code easier to maintain and test. The main packages are:
- `config`: Spring Security and cache configuration.
- `controller`: Handles incoming HTTP requests.
- `exception`: Custom exception classes and global exception handler.
- `feign`: Feign clients for communicating with external APIs.
- `filter`: Request filters for correlation ID and rate limiting.
- `service`: Contains the business logic of the application.

## Environment Variables

The following environment variables can be used to configure the application:

| Variable Name | Description |
| --- | --- |
| `USER1` | The base URL for the Frankfurter exchange rate API. |
| `USER2` | The base URL for the ExchangeRate-API. |
| `RATE_LIMIT_TOKEN` | The username for basic authentication. |
| `RATE_LIMIT_CAPACITY` | The password for basic authentication. |
| `PASSWORD1` | The admin username for basic authentication. |

To add these in IntelliJ:

    PASSWORD1={noop}admin;RATE_LIMIT_CAPACITY=2;RATE_LIMIT_TOKEN=2;USER1=admin1;USER2=admin2
