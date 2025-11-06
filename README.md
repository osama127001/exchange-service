### How to Run using Docker
To Build and Run the service using docker, navigate to the project directory and run the command given below.

    docker build -t my-springboot-app . && docker run -p 8080:8080 my-springboot-app

### API Security Reason
Basic Auth is simple and stateless, ideal for a backend service calling an external API for exchange rates. For simplicity, no password encoder is used, and two users (admin1 and admin2) with password admin are configured, avoiding the complexity of session or JWT management.

### Rate Limiting
2 requests per user per minute, after a minute 2 more requests are refilled
### Environment variables

