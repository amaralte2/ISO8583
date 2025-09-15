# Java Coding Standards and Best Practices

> **Note:** When suggesting answers or code examples, use Java 21 features where applicable.

This document outlines the coding standards and best practices to be followed in this Java project. Amazon Q Developer should adhere to these guidelines when generating or suggesting code.

## Code Style

-   **Naming Conventions:**
    -   Classes and Interfaces: PascalCase (e.g., `MyClass`, `MyInterface`).
    -   Methods and Variables: camelCase (e.g., `myMethod`, `myVariable`).
    -   Constants: UPPER_SNAKE_CASE (e.g., `MAX_ATTEMPTS`).
    -   Packages: lowercase (e.g., `com.example.project`).
-   **Indentation:** Use 4 spaces for indentation.
-   **Brace Style:** Use K&R style (opening brace on the same line as the declaration).
-   **Line Length:** Limit lines to 120 characters where possible.

## Documentation

-   **Javadoc:** All public classes, interfaces, methods, and fields should have comprehensive Javadoc comments explaining their purpose, parameters, return values, and exceptions.
-   **In-line Comments:** Use in-line comments sparingly for complex logic or non-obvious code sections.

## Error Handling

-   **Exception Handling:** Use specific exception types rather than broad `Exception` catches.
-   **Logging:** Use a consistent logging framework (e.g., SLF4j with Logback/Log4j2) for all logging. Avoid `System.out.println()` for debugging in production code.

## Performance and Resource Management

-   **Resource Closures:** Ensure all resources (e.g., streams, connections) are properly closed, preferably using try-with-resources.
-   **String Concatenation:** Use `StringBuilder` or `StringBuffer` for concatenating multiple strings in loops or performance-critical sections.

## Security

-   **Input Validation:** Validate all external inputs to prevent injection attacks and other vulnerabilities.
-   **Sensitive Data:** Handle sensitive data securely, avoiding hardcoding credentials or storing them in insecure locations.

## Design Principles

-   **SOLID Principles:** Strive to adhere to SOLID principles (Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, Dependency Inversion).
-   **Modularity:** Design code to be modular and loosely coupled.
-   **Testability:** Write code that is easily testable, promoting unit and integration testing.

## Specific Project Directives

-   **Framework Usage:** When generating code related to Spring Boot, ensure proper use of annotations and dependency injection.
-   **AWS SDK Usage:** When interacting with AWS services, use the official AWS SDK for Java and follow best practices for service clients and error handling.