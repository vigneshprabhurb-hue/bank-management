# Bank Management API

A comprehensive Spring Boot REST API for bank management with JWT authentication, role-based access control, Redis session management, and Kafka-based transaction processing.
## What's Inside?

- **Secure Authentication** - JWT tokens with roles and session tracking
- **Smart Access Control** - Three roles (Manager, Employee, User) with different permissions
- **One Session Rule** - Users can only be logged in from one place at a time (Redis magic!)
- **Real Banking Operations** - Deposit, withdraw, and transfer money
- **Async Processing** - Kafka handles transactions in the background
- **Transaction Analytics** - Find the highest transaction per user using Java Streams
- **API Playground** - Swagger UI to test everything without writing code
- **MySQL Database** - Reliable data storage

## Tech Stack

- **Spring Boot 4.0.3** - The latest and greatest
- **Spring Security + JWT** - Lock it down
- **MySQL 8.0** - Your data's home
- **Redis** - Lightning-fast session storage
- **Apache Kafka** - Async transaction processing
- **Swagger/OpenAPI** - Interactive API docs
- **Lombok** - Less boilerplate, more coffee

##  Quick Start

### What You'll Need

- Java 25 (yeah, we're living in the future)
- Docker (for MySQL, Redis, and Kafka)
- Maven (comes with the project)

### Get It Running

That's it! The script handles everything - starting Docker containers, compiling the code, and launching the app.

**Step by Step**

```bash
# 1. Start the infrastructure
docker-compose up -d

# 2. Wait a bit for MySQL to wake up
sleep 15

# 3. Set your Java version
export JAVA_HOME=$(/usr/libexec/java_home -v 25)

# 4. Run the app
./mvnw spring-boot:run
```

The app will be live at `http://localhost:8080`

## Test Accounts

We've set up some accounts for you to play with:

| Username | Password    | Role     | Starting Balance |
|----------|-------------|----------|------------------|
| manager  | manager123  | MANAGER  | $10,000          |
| employee | employee123 | EMPLOYEE | $5,000           |
| user     | user123     | USER     | $1,000           |

## 🎮 Try It Out

### Using Swagger (The Fun Way)

1. Open `http://localhost:8080/swagger-ui.html`
2. Click the **Authorize** button (top right)
3. Login first using `/api/auth/login` with one of the test accounts
4. Copy the token from the response
5. Paste it in the Authorize dialog
6. Now you can test any endpoint!

### Using cURL (The Classic Way)

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'
```

You'll get back a token. Copy it!

**Deposit Money:**
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "DEPOSIT",
    "amount": 500.0,
    "description": "Payday!"
  }'
```

**Check Your History:**
```bash
curl -X GET http://localhost:8080/api/transactions/history \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

##  Who Can Do What?

###  MANAGER
The boss. Can do everything:
- Create, view, update, delete any user
- View all transactions
- Access analytics

###  EMPLOYEE  
The helpful staff:
- Manage user accounts
- View user transactions
- Help with account operations

###  USER
Regular folks like you and me:
- View own account
- Make deposits and withdrawals
- Transfer money to others
- Check transaction history

##  API Endpoints

### Authentication
- `POST /api/auth/login` - Get your access token
- `POST /api/auth/logout` - Sign out (kills your session)

### User Management
- `POST /api/users` - Create new user (Manager/Employee)
- `GET /api/users` - List all users (Manager/Employee)
- `GET /api/users/{id}` - Get user details (Manager/Employee)
- `GET /api/users/me` - Your own account info
- `PUT /api/users/{id}` - Update user (Manager/Employee)
- `DELETE /api/users/{id}` - Remove user (Manager/Employee)

### Transactions
- `POST /api/transactions` - Deposit, withdraw, or transfer
- `GET /api/transactions/history` - Your transaction history
- `GET /api/transactions/highest-per-user` - Analytics (Manager)

## How Transactions Work

Here's what happens when you make a transaction:

1. **You send the request** → API validates everything
2. **Balance updates** → Your account balance changes immediately  
3. **Kafka gets notified** → Transaction sent to message queue
4. **Background processing** → Kafka consumer picks it up
5. **History saved** → Transaction recorded in database

This async approach means the API responds fast while Kafka handles the heavy lifting in the background.

## Cool Features

### Single Session Enforcement
Try logging in from two places - the first session gets kicked out. We use Redis to track active sessions with a 5-minute timeout.

```

### Smart Error Handling
Kafka consumer uses `ErrorHandlingDeserializer` to gracefully handle any serialization issues.

##  Docker Services

The `docker-compose.yml` sets up:
- **MySQL** on port 3306 (database: bank, user: root, password: root)
- **Redis** on port 6379 (session storage)
- **Kafka** on port 9092 (message broker)
- **Zookeeper** on port 2181 (Kafka coordinator)

##  Configuration

Key settings in `application.properties`:

```properties
# Session expires after 5 minutes of inactivity
session.timeout.minutes=5

# JWT token valid for 1 hour
jwt.expiration=3600000

# Kafka topic for transactions
kafka.topic.transaction=bank-transactions
```

## Project Structure

```
src/main/java/com/management/bank/bankmanagement/
├── config/              # Spring configuration (Security, Kafka, Redis, Swagger)
├── controller/          # REST API endpoints
├── dto/                 # Request/Response objects
├── entity/              # Database models (User, Transaction)
├── exception/           # Error handling
├── kafka/               # Kafka consumer for transactions
├── repository/          # Database access layer
├── security/            # JWT and authentication logic
├── service/             # Business logic
└── serviceimpl/         # Service implementations
```
