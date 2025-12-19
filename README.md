# Transaction Management Backend Service

A simple Spring Boot backend service for managing accounts and processing financial transactions with strong consistency guarantees, transactional integrity, and comprehensive error handling.

## 🚀 Features

- **Account Management**: Create and retrieve accounts with validation
- **Transaction Processing**: Support for DEPOSIT, WITHDRAWAL, and TRANSFER transactions
- **Transaction History**: Retrieve complete transaction history with pagination support
- **Data Integrity**: 
  - Transactional boundaries with `@Transactional` for atomic operations
  - Pessimistic locking to prevent concurrent modification issues
  - Optimistic locking with `@Version` annotation
- **Validation**: Comprehensive input validation using Bean Validation
- **Error Handling**: Global exception handler with appropriate HTTP status codes
- **API Documentation**: Interactive Swagger/OpenAPI documentation
- **Layered Architecture**: Clean separation of concerns (Controller → Service → Repository)

## 🛠 Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - Data persistence layer
- **PostgreSQL** - Relational database
- **Maven** - Build and dependency management
- **Swagger/OpenAPI** - API documentation
- **H2 Database** - In-memory database for testing

## 📋 Prerequisites

Before running this application, ensure you have:

1. **Java 17** or higher
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **PostgreSQL 12+** (for production)
   ```bash
   psql --version
   ```

## 🚀 Quick Start

### Option 1: Local Development

1. **Clone the repository**
   ```bash
   git clone <this repo url>
   cd transaction-management-service
   ```

2. **Create PostgreSQL Database**
   ```bash
   createdb transaction_db
   # Or using psql:
   psql -c "CREATE DATABASE transaction_db;"
   ```

3. **Configure Database Connection**
   
   Update `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/transaction_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access the Application**
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html` (or `/swagger-ui.html` if configured)
   - API Docs: `http://localhost:8080/api-docs`

### Option 2: Docker (Recommended)

1. **Build and run with Docker Compose**
   ```bash
   docker-compose up -d
   ```

   This will start:
   - PostgreSQL database
   - Spring Boot application

2. **Access the application**
   - API: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html` (or `/swagger-ui.html` if configured)

## 📚 API Documentation

### Interactive API Documentation

Once the application is running, access the Swagger UI at:
```
http://localhost:8080/swagger-ui/index.html
```

**Note**: If the above path doesn't work, try: `http://localhost:8080/swagger-ui.html`

This provides an interactive interface to explore and test all API endpoints.

### API Endpoints

#### Account Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/accounts` | Create a new account |
| GET | `/api/accounts/{id}` | Get account by ID |
| GET | `/api/accounts/number/{accountNumber}` | Get account by account number |

#### Transaction Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/transactions` | Process a transaction (DEPOSIT, WITHDRAWAL, TRANSFER) |
| GET | `/api/transactions/history/{accountNumber}` | Get transaction history |
| GET | `/api/transactions/history/{accountNumber}/paged` | Get paginated transaction history |

### Example Requests

#### Create Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC001",
    "accountHolderName": "John Doe",
    "initialBalance": 1000.00
  }'
```

#### Make a Deposit
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DEPOSIT",
    "amount": 500.00,
    "accountNumber": "ACC001",
    "description": "Salary deposit"
  }'
```

#### Transfer Funds
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "TRANSFER",
    "amount": 200.00,
    "accountNumber": "ACC001",
    "targetAccountNumber": "ACC002",
    "description": "Transfer to account 2"
  }'
```

#### Get Transaction History
```bash
curl http://localhost:8080/api/transactions/history/ACC001
```

## 🏗 Project Structure

```
transaction-management-service/
├── src/
│   ├── main/
│   │   ├── java/com/transaction/service/
│   │   │   ├── TransactionManagementApplication.java
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST Controllers
│   │   │   ├── service/             # Business Logic Layer
│   │   │   ├── repository/          # Data Access Layer
│   │   │   ├── model/               # JPA Entity Classes
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── exception/           # Exception Handling
│   │   │   └── enums/               # Enumerations
│   │   └── resources/
│   │       └── application.properties
│   └── test/                        # Test classes
├── docker/
│   └── Dockerfile
├── docker-compose.yml
├── pom.xml
├── .gitignore
├── LICENSE
└── README.md
```

## 🏛 Architecture

The application follows a **layered architecture** pattern:

1. **Controller Layer** (`controller/`)
   - Handles HTTP requests and responses
   - Validates input using DTOs
   - Maps responses to appropriate HTTP status codes

2. **Service Layer** (`service/`)
   - Contains business logic
   - Manages transactional boundaries
   - Implements validation rules

3. **Repository Layer** (`repository/`)
   - Data access using Spring Data JPA
   - Custom queries for complex operations
   - Pessimistic locking for concurrent access

4. **Model Layer** (`model/`)
   - JPA entities representing database tables
   - Relationships and constraints

## 🔒 Key Features

### Transaction Management
- **Atomic Operations**: All database operations within a transaction are atomic
- **Pessimistic Locking**: Prevents concurrent modification of accounts during transactions
- **Optimistic Locking**: Version field prevents lost updates

### Data Integrity
- **Validation Rules**: Prevent invalid state transitions
- **Balance Checks**: Validates sufficient funds before withdrawals/transfers
- **Unique Constraints**: Ensures account numbers are unique
- **Referential Integrity**: Foreign key constraints maintain data consistency

### Error Handling
- **Custom Exceptions**: Business-specific exceptions (InsufficientFundsException, InvalidTransactionException)
- **Global Exception Handler**: Consistent error response format
- **Validation Errors**: Detailed validation error messages
- **HTTP Status Codes**: Appropriate status codes (400, 404, 500)

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
The project includes:
- Unit tests for service layer
- Integration tests for API endpoints
- Repository tests

### Manual Testing
Use the provided test script:
```bash
./test-api.sh
```

## 🐳 Docker Support

### Build Docker Image
```bash
docker build -t transaction-management-service .
```

### Run with Docker Compose
```bash
docker-compose up -d
```

### Stop Services
```bash
docker-compose down
```

## 📊 Database

### View Database Contents
```bash
# Using the provided script
./check-database.sh

# Or directly with psql
psql -d transaction_db -c "SELECT * FROM accounts;"
psql -d transaction_db -c "SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 10;"
```

See `DATABASE_QUERIES.md` for more database query examples.

## 🔧 Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/transaction_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

## 🐛 Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running: `pg_isready`
- Verify database credentials in `application.properties`
- Check if database exists: `psql -l | grep transaction_db`

### Port Already in Use
- Change port in `application.properties`: `server.port=8081`
- Or stop the process using port 8080: `lsof -ti:8080 | xargs kill`

### Maven Build Issues
- Ensure Java 17 is installed: `java -version`
- Clean and rebuild: `mvn clean install -U`
- Check Maven version: `mvn -version`

### Application Won't Start
- Check logs for specific error messages
- Verify database is accessible
- Ensure all required environment variables are set

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👤 Author

Created as a portfolio project demonstrating:
- Spring Boot backend development
- RESTful API design
- Database transaction management
- Layered architecture patterns
- Error handling and validation

## 📄 Additional Documentation
- [Database Queries](DATABASE_QUERIES.md)

---

**Note**: This is a portfolio project demonstrating backend development skills with Spring Boot, JPA, and PostgreSQL.
