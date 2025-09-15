# Genfare Integration Guidelines

## Coding Standards
- Follow Spring Boot best practices
- Use dependency injection with @Autowired or constructor injection
- Implement proper exception handling with custom exceptions
- Maintain separation of concerns between controller, service, and utility layers

## Message Processing Rules
- All ISO 8583 messages must be validated before processing
- Use IsoMessageBuilder for constructing messages
- Handle encoding/decoding through MessageEncoder and MessageDecoder utilities
- Log all transaction attempts and results

## Error Handling
- Use GlobalExceptionHandler for centralized error management
- Throw specific exceptions: IsoMessageException, TransactionException, ValidationException
- Return ValidationError objects for client-facing validation issues

## Testing Requirements
- Write unit tests for all new functionality
- Mock external dependencies in tests
- Test both success and failure scenarios
- Maintain existing test naming conventions

## Configuration Management
- Store environment-specific values in application.yml
- Keep ISO 8583 field definitions in j8583.xml
- Use Spring profiles for different environments