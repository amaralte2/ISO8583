# Genfare-Worldpay Integration Project Context

## Project Overview
- **Name**: Genfare-Worldpay Integration
- **Workspace**: D:\Projects\genfare-worldpay-integration
- **Type**: Java Spring Boot application
- **Purpose**: ISO 8583 message processing for payment integration between Genfare and Worldpay
- **Build Tool**: Maven
- **Main Package**: com.genfare.cloud

## Key Components
- **Controller**: AuthorizationMessageController - REST endpoints for payment authorization
- **Service**: Iso8583MessageService - Core business logic for ISO 8583 processing
- **Models**: AuthTransactionRequest, ValidationError - Data transfer objects
- **Utils**: MessageEncoder, MessageDecoder, IsoMessageBuilder, Iso8583ValidationUtil
- **Config**: MessageFactoryConfig, RestTemplateConfig
- **Exceptions**: GlobalExceptionHandler, IsoMessageException, TransactionException, ValidationException

## Configuration Files
- **application.yml**: Spring Boot configuration
- **j8583.xml**: ISO 8583 message field definitions
- **pom.xml**: Maven dependencies and build configuration

## Test Coverage
- Comprehensive unit tests for all components in src/test/java
- Test classes mirror main package structure

## Remember
- Always consider ISO 8583 message format requirements
- Follow existing package structure when adding new components
- Maintain test coverage for new functionality