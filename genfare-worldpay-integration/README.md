# Genfare Worldpay Integration

A Spring Boot application that provides ISO 8583 message processing for payment transactions between Genfare systems and Worldpay payment processor.

## Overview

This application serves as a payment gateway integration that handles authorization requests using ISO 8583 messaging protocol. It processes payment transactions by converting REST API requests into ISO 8583 messages and communicating with Worldpay's certification environment.

## Features

- ISO 8583 message creation and processing
- RESTful API for payment authorization requests
- Integration with Worldpay payment processor
- Request validation and error handling
- Retry mechanism for failed transactions
- Comprehensive logging and monitoring

## Technology Stack

- **Java 21**
- **Spring Boot 3.5.4**
- **Maven** for dependency management
- **j8583** library for ISO 8583 message handling
- **Spring Validation** for request validation
- **Spring Retry** for transaction retry logic
- **Lombok** for code generation

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- Access to Worldpay certification environment

## Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd Genfare-Worldpay-Integration
```

2. Build the application:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on port 8080 by default.

## Configuration

Configure the application by modifying `src/main/resources/application.yml`:

```yaml
worldpay:
  auth:
    url: https://ws-cert.vantiv.com/merchant/payments/authRaft/v1/authId/generate
    client-id: <your-client-id>
  transaction:
    url: https://ws-cert.vantiv.com/merchant/payments/authRaft/v1/authId/transaction
    isUseASCIIPrefix: true
  host: 'ws-cert.vantiv.com'

server:
  port: 8080

logging:
  level:
    com.genfare.cloud: DEBUG
```

## API Endpoints

### Send Authorization Request

**POST** `/api/iso/send-authorization`

Processes a payment authorization request by creating an ISO 8583 message and sending it to Worldpay.

**Request Body:**
```json
{
  "amount": "1000",
  "cardNumber": "4111111111111111",
  "expiryDate": "1225",
  "merchantId": "123456789",
  "terminalId": "12345678"
}
```

**Response:**
- `200 OK`: Authorization successful with response details
- `400 Bad Request`: Invalid request or processing error

## Project Structure

```
src/
├── main/
│   ├── java/com/genfare/cloud/
│   │   ├── config/           # Configuration classes
│   │   ├── controller/       # REST controllers
│   │   ├── exception/        # Custom exceptions
│   │   ├── initializer/      # Application initializers
│   │   ├── model/           # Data models and DTOs
│   │   ├── service/         # Business logic services
│   │   └── GenfareWorldpayIntegrationApplication.java
│   └── resources/
│       ├── application.yml   # Application configuration
│       └── j8583.xml        # ISO 8583 message configuration
└── test/                    # Test classes
```

## Key Components

- **AuthorizationMessageController**: REST endpoint for payment authorization
- **Iso8583MessageService**: Handles ISO 8583 message transmission
- **IsoMessageBuilder**: Constructs ISO 8583 messages from request data
- **AuthenticationService**: Manages authentication with Worldpay
- **Iso8583ValidationService**: Validates ISO message format and content

## Error Handling

The application includes custom exception handling for:
- `AuthenticationException`: Authentication failures with Worldpay
- `TransactionException`: Transaction processing errors
- `ValidationException`: Request validation failures

## Logging

The application uses SLF4J with Logback for logging. Debug level logging is enabled for the `com.genfare.cloud` package to provide detailed transaction information.

## Testing

Run tests using Maven:
```bash
mvn test
```

## Deployment

### Building JAR
```bash
mvn clean package
```

### Running JAR
```bash
java -jar target/Genfare-Worldpay-Integration-0.0.1-SNAPSHOT.jar
```

## Security Considerations

- Ensure sensitive configuration values (client IDs, credentials) are externalized
- Use HTTPS in production environments
- Implement proper authentication and authorization
- Follow PCI DSS compliance requirements for payment data handling

## Monitoring and Health Checks

The application includes Spring Boot Actuator endpoints for monitoring:
- Health check: `GET /actuator/health`
- Application info: `GET /actuator/info`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## Support

For technical support or questions, please contact the development team or create an issue in the project repository.

## License

[Add appropriate license information]