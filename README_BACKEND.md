# Carbon Trading Service - Backend API

A Spring Boot backend application for carbon credit trading, built for TechTrek 2026 Hackathon.

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Gradle (included via wrapper)

### Running the Application

1. **Build and run the application:**
   ```bash
   ./gradlew bootRun
   ```

2. **The server will start on:**
   ```
   http://localhost:8080/api/v1
   ```

3. **Access H2 Database Console (optional):**
   ```
   http://localhost:8080/h2-console
   ```
   - JDBC URL: `jdbc:h2:mem:carbontrade`
   - Username: `sa`
   - Password: (leave empty)

## 📋 Test Accounts

The application comes with pre-loaded test data:

| Company | Username | Password |
|---------|----------|----------|
| DBS Bank | `dbs` | `password123` |
| Tesla Inc | `tesla` | `password123` |
| Microsoft Corp | `microsoft` | `password123` |
| Apple Inc | `apple` | `password123` |
| Amazon | `amazon` | `password123` |

## 🔐 Authentication

### 1. Register a new company
```bash
POST /auth/register
Content-Type: application/json

{
  "companyName": "My Company",
  "username": "mycompany",
  "password": "password123"
}
```

### 2. Login
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "dbs",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "companyId": 1,
  "companyName": "DBS Bank",
  "username": "dbs"
}
```

## 📡 API Endpoints

### Account & Dashboard

#### Get Account Balance
```bash
GET /account/balance
Authorization: Bearer <token>
```

**Response:**
```json
{
  "companyName": "DBS Bank",
  "carbonBalance": 5000,
  "cashBalance": 100000.50
}
```

### Requests Management

#### Get My Requests (Outgoing)
```bash
GET /requests/my
Authorization: Bearer <token>
```

#### Get Incoming Requests
```bash
GET /requests/incoming
Authorization: Bearer <token>
```

#### Create New Request
```bash
POST /requests/new
Authorization: Bearer <token>
Content-Type: application/json

{
  "targetCompanyId": 2,
  "price": 55.0,
  "quantity": 200,
  "reason": "Quarterly offset requirement",
  "type": "BUY"
}
```

#### Update Request
```bash
PUT /requests/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "price": 58.0,
  "quantity": 180,
  "reason": "Updated requirement"
}
```

#### Delete Request
```bash
DELETE /requests/{id}
Authorization: Bearer <token>
```

#### Accept/Reject Request
```bash
PATCH /requests/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "ACCEPTED"
}
```
(Use "ACCEPTED" or "REJECTED")

#### Bulk Accept/Reject
```bash
POST /requests/bulk-action
Authorization: Bearer <token>
Content-Type: application/json

{
  "ids": [1, 2, 3],
  "status": "ACCEPTED"
}
```

#### Get Overdue Requests (Alerts)
```bash
GET /requests/alerts
Authorization: Bearer <token>
```

## 🧪 Testing with cURL

### Example: Login and Get Balance
```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dbs","password":"password123"}' \
  | jq -r '.token')

# 2. Get Balance
curl -X GET http://localhost:8080/api/v1/account/balance \
  -H "Authorization: Bearer $TOKEN"

# 3. Get My Requests
curl -X GET http://localhost:8080/api/v1/requests/my \
  -H "Authorization: Bearer $TOKEN"

# 4. Get Incoming Requests
curl -X GET http://localhost:8080/api/v1/requests/incoming \
  -H "Authorization: Bearer $TOKEN"
```

## 📊 Sample Data

The application initializes with:
- **5 companies** with varying carbon and cash balances
- **7 sample requests** (including 2 overdue requests)
- All requests are in PENDING status

### Company Initial Balances

| Company | Carbon Balance | Cash Balance |
|---------|---------------|--------------|
| DBS Bank | 5,000 tonnes | $100,000 |
| Tesla Inc | 3,000 tonnes | $250,000 |
| Microsoft | 7,500 tonnes | $500,000 |
| Apple Inc | 4,200 tonnes | $350,000 |
| Amazon | 6,000 tonnes | $400,000 |

## 🔧 Configuration

Key configuration in `application.properties`:

- **Server Port:** 8080
- **Context Path:** /api/v1
- **Database:** H2 In-Memory (for quick testing)
- **JWT Secret:** Configured in application.properties
- **JWT Expiration:** 24 hours (86400000 ms)

## 🌐 CORS Configuration

The backend is configured to accept requests from:
- `http://localhost:3000` (React default)
- `http://localhost:5173` (Vite default)

## 📝 Request/Response Schema

### Request Object
```json
{
  "id": 1,
  "requestDate": "2026-01-07T10:30:00Z",
  "companyName": "Tesla Inc",
  "carbonUnitPrice": 55.0,
  "carbonQuantity": 200,
  "requestReason": "Quarterly offset",
  "requestType": "BUY",
  "status": "PENDING",
  "isOverdue": false,
  "requestorCompanyId": 2,
  "targetCompanyId": 1
}
```

### Request Types
- `BUY`: Requestor wants to buy carbon credits from target
- `SELL`: Requestor wants to sell carbon credits to target

### Request Status
- `PENDING`: Waiting for target company to accept/reject
- `ACCEPTED`: Target company accepted the request
- `REJECTED`: Target company rejected the request

## 🎯 Business Logic

### When a Request is Accepted:

**BUY Request:**
- Requestor: Loses cash, gains carbon credits
- Target: Gains cash, loses carbon credits

**SELL Request:**
- Requestor: Gains cash, loses carbon credits
- Target: Loses cash, gains carbon credits

### Validation:
- Can only update/delete your own pending requests
- Can only accept/reject requests made to your company
- System validates sufficient balances before accepting

### Overdue Alerts:
- Requests older than 7 days are marked as overdue
- Use `/requests/alerts` endpoint to get overdue requests

## 🚨 Error Handling

The API returns structured error responses:

```json
{
  "status": 400,
  "message": "Error description",
  "timestamp": "2026-01-07T10:30:00"
}
```

Common HTTP Status Codes:
- `200`: Success
- `400`: Bad Request (validation errors)
- `401`: Unauthorized (invalid/missing token)
- `404`: Not Found
- `500`: Internal Server Error

## 🔍 Development Notes

### Switching to PostgreSQL

To use PostgreSQL instead of H2, update `application.properties`:

```properties
# Comment out H2 configuration
# spring.datasource.url=jdbc:h2:mem:carbontrade
# spring.h2.console.enabled=true

# Add PostgreSQL configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/carbontrade
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### Building for Production

```bash
./gradlew build
java -jar build/libs/carbon-trading-service-0.0.1-SNAPSHOT.jar
```

## 📚 Technology Stack

- **Spring Boot 4.0.1**
- **Spring Security** with JWT
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Lombok** (reducing boilerplate)
- **Gradle** (build tool)

## 🎉 Ready for Frontend Integration

The backend is fully configured with CORS and ready to accept requests from your React frontend running on localhost:3000 or localhost:5173.

Happy coding! 🚀

