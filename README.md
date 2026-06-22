# Employee CRUD GraphQL

A Spring Boot application that provides CRUD operations for employees using GraphQL API.

## Overview

This project demonstrates a complete employee management system built with:
- **Spring Boot 4.0.6** with Java 21
- **GraphQL** for API queries and mutations
- **Spring Data JPA** for data persistence
- **H2 Database** for in-memory data storage
- **Lombok** for reducing boilerplate code
- **Spring Validation** for input validation

## Features

- **Employee Management**: Create, read, update, and delete employees
- **GraphQL API**: Efficient data fetching with GraphQL queries and mutations
- **Pagination**: Support for paginated employee listings
- **Validation**: Input validation for employee data
- **Error Handling**: Centralized exception handling
- **Testing**: Comprehensive unit and integration tests

## Employee Entity

The system manages employees with the following attributes:
- **ID**: Unique identifier
- **First Name**: Employee's first name
- **Middle Initial**: Employee's middle initial
- **Last Name**: Employee's last name
- **Date of Birth**: Employee's birth date
- **Date of Employment**: Employment start date
- **Status**: Employee status (enum)

## Technology Stack

- **Java 21** - Latest LTS version
- **Spring Boot 4.0.6** - Application framework
- **Spring GraphQL** - GraphQL support
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database
- **Lombok** - Code generation
- **Spring Validation** - Input validation
- **JUnit 5** - Testing framework

## Getting Started

### Prerequisites

- Java 21 or later
- Gradle 8.0 or later

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:
   ```bash
   ./gradlew bootRun
   ```

The application will start on `http://localhost:8080`

### GraphQL Playground

Access the GraphQL playground at:
```
http://localhost:8080/graphiql
```

## API Endpoints

### GraphQL Endpoint
- **POST** `/graphql` - Main GraphQL endpoint

### REST Endpoints
- **GET** `/employees/{page}/{size}` - Get paginated employees (REST API)
- **POST** `/employees` - Create new employee (REST API)
- **GET** `/employees/{id}` - Get employee by ID (REST API)
- **PUT** `/employees/{id}` - Update employee (REST API)
- **DELETE** `/employees/{id}` - Delete employee (REST API)

## Sample GraphQL Queries

### Find All Employees
```graphql
query {
  findAllEmployees(page: 0, pageSize: 10) {
    id
    firstName
    lastName
    dateOfBirth
    dateOfEmployment
    status
  }
}
```

### Get Employee by ID
```graphql
query {
  employeeById(id: "employee-id") {
    id
    firstName
    lastName
    dateOfBirth
    dateOfEmployment
    status
  }
}
```

### Create Employee
```graphql
mutation {
  createEmployee(employee: {
    firstName: "John"
    lastName: "Doe"
    dateOfBirth: "1990-01-01"
    dateOfEmployment: "2020-01-01"
    status: ACTIVE
  }) {
    id
    firstName
    lastName
    status
  }
}
```

## API Consumer Files

The project root includes HTTP request files for easy API exploration:
- **`REST-Employee.http`** — REST CRUD operations and actuator health check
- **`GraphQL-Employee.http`** — GraphQL queries and mutations

Open these files in IntelliJ IDEA or VS Code (with REST Client extension) and execute requests directly.

## Date Format

- **REST API**: uses `dd-MM-yyyy` format for date fields (e.g., `"17-09-2012"`)
- **GraphQL API**: uses ISO `yyyy-MM-dd` format for date fields (e.g., `"1990-01-15"`)

## Testing

Run the test suite:
```bash
./gradlew test
```

The project includes:
- Unit tests for services, controllers, and DTOs
- Integration tests for the complete application flow
- GraphQL endpoint testing

## Project Structure

```
src/
├── main/java/com/employeecrud/
│   ├── controllers/          # REST and GraphQL controllers
│   ├── dto/                  # Data Transfer Objects
│   ├── entities/             # JPA entities
│   ├── exceptions/           # Custom exceptions
│   ├── mappers/              # Object mapping
│   ├── repositories/         # JPA repositories
│   ├── services/             # Business logic
│   └── config/               # Configuration classes
└── test/                     # Test classes
```

## Database

The application uses H2 in-memory database. Access the H2 console at:
```
http://localhost:8080/h2-console
```

- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (empty)

## Development

### Building the Project
```bash
./gradlew build
```

### Code Formatting
The project uses standard Java formatting conventions.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Run the test suite
6. Submit a pull request

## License

This project is licensed under the MIT License.
