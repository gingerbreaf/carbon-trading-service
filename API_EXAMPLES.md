# API Request Examples

Complete examples for testing all endpoints with sample data.

---

## 1. Authentication

### Register New Company
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "Test Company Ltd",
    "username": "testco",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "companyId": 6,
  "companyName": "Test Company Ltd",
  "username": "testco"
}
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dbs",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJjb21wYW55SWQiOjEsInN1YiI6ImRicyIsImlhdCI6MTczNjIzMjAwMCwiZXhwIjoxNzM2MzE4NDAwfQ.xxx",
  "type": "Bearer",
  "companyId": 1,
  "companyName": "DBS Bank",
  "username": "dbs"
}
```

---

## 2. Account Management

### Get Balance
```bash
# First, get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dbs","password":"password123"}' \
  | jq -r '.token')

# Then get balance
curl -X GET http://localhost:8080/api/v1/account/balance \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
{
  "companyName": "DBS Bank",
  "carbonBalance": 5000.00,
  "cashBalance": 100000.00
}
```

---

## 3. Request Management

### Get My Outgoing Requests
```bash
curl -X GET http://localhost:8080/api/v1/requests/my \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "id": 3,
    "requestDate": "2026-01-06T13:39:01.778638",
    "companyName": "Apple Inc",
    "carbonUnitPrice": 58.00,
    "carbonQuantity": 150,
    "requestReason": "Monthly carbon offset requirement",
    "requestType": "BUY",
    "status": "PENDING",
    "isOverdue": false,
    "requestorCompanyId": 1,
    "targetCompanyId": 4
  },
  {
    "id": 5,
    "requestDate": "2026-01-04T13:39:01.778646",
    "companyName": "Tesla Inc",
    "carbonUnitPrice": 60.00,
    "carbonQuantity": 100,
    "requestReason": "Liquidating excess inventory",
    "requestType": "SELL",
    "status": "PENDING",
    "isOverdue": false,
    "requestorCompanyId": 1,
    "targetCompanyId": 2
  }
]
```

### Get Incoming Requests
```bash
curl -X GET http://localhost:8080/api/v1/requests/incoming \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "id": 1,
    "requestDate": "2026-01-05T13:39:01.778588",
    "companyName": "DBS Bank",
    "carbonUnitPrice": 55.00,
    "carbonQuantity": 200,
    "requestReason": "Need carbon credits for quarterly offset",
    "requestType": "BUY",
    "status": "PENDING",
    "isOverdue": false,
    "requestorCompanyId": 2,
    "targetCompanyId": 1
  }
]
```

### Create New Request (BUY)
```bash
curl -X POST http://localhost:8080/api/v1/requests/new \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "targetCompanyId": 2,
    "price": 60.00,
    "quantity": 150,
    "reason": "Quarterly sustainability target",
    "type": "BUY"
  }'
```

**Response:**
```json
{
  "id": 8,
  "requestDate": "2026-01-07T13:45:00.123456",
  "companyName": "Tesla Inc",
  "carbonUnitPrice": 60.00,
  "carbonQuantity": 150,
  "requestReason": "Quarterly sustainability target",
  "requestType": "BUY",
  "status": "PENDING",
  "isOverdue": false,
  "requestorCompanyId": 1,
  "targetCompanyId": 2
}
```

### Create New Request (SELL)
```bash
curl -X POST http://localhost:8080/api/v1/requests/new \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "targetCompanyId": 3,
    "price": 52.50,
    "quantity": 200,
    "reason": "Surplus from renewable energy projects",
    "type": "SELL"
  }'
```

### Update Existing Request
```bash
# Update request with ID 8
curl -X PUT http://localhost:8080/api/v1/requests/8 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "price": 62.00,
    "quantity": 180,
    "reason": "Updated quarterly target"
  }'
```

**Response:**
```json
{
  "id": 8,
  "requestDate": "2026-01-07T13:45:00.123456",
  "companyName": "Tesla Inc",
  "carbonUnitPrice": 62.00,
  "carbonQuantity": 180,
  "requestReason": "Updated quarterly target",
  "requestType": "BUY",
  "status": "PENDING",
  "isOverdue": false,
  "requestorCompanyId": 1,
  "targetCompanyId": 2
}
```

### Delete Request
```bash
# Delete request with ID 8
curl -X DELETE http://localhost:8080/api/v1/requests/8 \
  -H "Authorization: Bearer $TOKEN"
```

**Response:** 204 No Content

### Accept Request
```bash
# Login as Tesla to accept DBS's SELL request (ID 5)
TOKEN_TESLA=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tesla","password":"password123"}' \
  | jq -r '.token')

# Accept the request
curl -X PATCH http://localhost:8080/api/v1/requests/5/status \
  -H "Authorization: Bearer $TOKEN_TESLA" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "ACCEPTED"
  }'
```

**Response:**
```json
{
  "id": 5,
  "requestDate": "2026-01-04T13:39:01.778646",
  "companyName": "Tesla Inc",
  "carbonUnitPrice": 60.00,
  "carbonQuantity": 100,
  "requestReason": "Liquidating excess inventory",
  "requestType": "SELL",
  "status": "ACCEPTED",
  "isOverdue": false,
  "requestorCompanyId": 1,
  "targetCompanyId": 2
}
```

**What happens:**
- DBS (requestor) gains: $6,000 cash
- DBS (requestor) loses: 100 carbon credits
- Tesla (target) loses: $6,000 cash
- Tesla (target) gains: 100 carbon credits

### Reject Request
```bash
curl -X PATCH http://localhost:8080/api/v1/requests/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "REJECTED"
  }'
```

### Bulk Accept Multiple Requests
```bash
# Accept requests with IDs 1, 2, and 4
curl -X POST http://localhost:8080/api/v1/requests/bulk-action \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "ids": [1, 2, 4],
    "status": "ACCEPTED"
  }'
```

**Response:**
```json
[
  {
    "id": 1,
    "requestDate": "2026-01-05T13:39:01.778588",
    "companyName": "DBS Bank",
    "carbonUnitPrice": 55.00,
    "carbonQuantity": 200,
    "requestReason": "Need carbon credits for quarterly offset",
    "requestType": "BUY",
    "status": "ACCEPTED",
    "isOverdue": false,
    "requestorCompanyId": 2,
    "targetCompanyId": 1
  },
  {
    "id": 2,
    "requestDate": "2026-01-02T13:39:01.778629",
    "companyName": "DBS Bank",
    "carbonUnitPrice": 52.00,
    "carbonQuantity": 300,
    "requestReason": "Surplus credits available",
    "requestType": "SELL",
    "status": "ACCEPTED",
    "isOverdue": false,
    "requestorCompanyId": 3,
    "targetCompanyId": 1
  },
  {
    "id": 4,
    "requestDate": "2025-12-28T13:39:01.778642",
    "companyName": "DBS Bank",
    "carbonUnitPrice": 50.00,
    "carbonQuantity": 500,
    "requestReason": "Excess carbon credits from renewable projects",
    "requestType": "SELL",
    "status": "ACCEPTED",
    "isOverdue": true,
    "requestorCompanyId": 5,
    "targetCompanyId": 1
  }
]
```

### Get Overdue Requests (Alerts)
```bash
curl -X GET http://localhost:8080/api/v1/requests/alerts \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
[
  {
    "id": 4,
    "requestDate": "2025-12-28T13:39:01.778642",
    "companyName": "DBS Bank",
    "carbonUnitPrice": 50.00,
    "carbonQuantity": 500,
    "requestReason": "Excess carbon credits from renewable projects",
    "requestType": "SELL",
    "status": "PENDING",
    "isOverdue": true,
    "requestorCompanyId": 5,
    "targetCompanyId": 1
  }
]
```

---

## 4. Complete Workflow Example

### Scenario: DBS wants to buy carbon credits from Tesla

```bash
# Step 1: Login as DBS
TOKEN_DBS=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dbs","password":"password123"}' \
  | jq -r '.token')

# Step 2: Check current balance
echo "DBS Balance Before:"
curl -s -X GET http://localhost:8080/api/v1/account/balance \
  -H "Authorization: Bearer $TOKEN_DBS" | jq

# Step 3: Create BUY request to Tesla
NEW_REQUEST=$(curl -s -X POST http://localhost:8080/api/v1/requests/new \
  -H "Authorization: Bearer $TOKEN_DBS" \
  -H "Content-Type: application/json" \
  -d '{
    "targetCompanyId": 2,
    "price": 55.00,
    "quantity": 100,
    "reason": "Need credits for Q1 offset",
    "type": "BUY"
  }')

REQUEST_ID=$(echo $NEW_REQUEST | jq -r '.id')
echo "Created request ID: $REQUEST_ID"

# Step 4: Login as Tesla
TOKEN_TESLA=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tesla","password":"password123"}' \
  | jq -r '.token')

# Step 5: Tesla checks incoming requests
echo "Tesla's Incoming Requests:"
curl -s -X GET http://localhost:8080/api/v1/requests/incoming \
  -H "Authorization: Bearer $TOKEN_TESLA" | jq

# Step 6: Tesla accepts the request
echo "Tesla Accepts Request:"
curl -s -X PATCH http://localhost:8080/api/v1/requests/$REQUEST_ID/status \
  -H "Authorization: Bearer $TOKEN_TESLA" \
  -H "Content-Type: application/json" \
  -d '{"status": "ACCEPTED"}' | jq

# Step 7: Check updated balances
echo "DBS Balance After:"
curl -s -X GET http://localhost:8080/api/v1/account/balance \
  -H "Authorization: Bearer $TOKEN_DBS" | jq

echo "Tesla Balance After:"
curl -s -X GET http://localhost:8080/api/v1/account/balance \
  -H "Authorization: Bearer $TOKEN_TESLA" | jq
```

**Expected Results:**
- DBS: -$5,500 cash, +100 carbon credits
- Tesla: +$5,500 cash, -100 carbon credits

---

## 5. Error Handling Examples

### Invalid Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "invalid",
    "password": "wrong"
  }'
```

**Response:** 401 Unauthorized
```json
{
  "status": 401,
  "message": "Invalid username or password",
  "timestamp": "2026-01-07T13:50:00"
}
```

### Missing Required Field
```bash
curl -X POST http://localhost:8080/api/v1/requests/new \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "targetCompanyId": 2,
    "price": 55.00
  }'
```

**Response:** 400 Bad Request
```json
{
  "status": 400,
  "errors": {
    "quantity": "Quantity is required",
    "reason": "Reason is required",
    "type": "Type is required (BUY or SELL)"
  },
  "timestamp": "2026-01-07T13:50:00"
}
```

### Unauthorized Access
```bash
curl -X GET http://localhost:8080/api/v1/account/balance
```

**Response:** 401 Unauthorized

### Insufficient Balance
```bash
# Try to accept a request when you don't have enough cash/carbon
curl -X PATCH http://localhost:8080/api/v1/requests/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "ACCEPTED"}'
```

**Response:** 400 Bad Request
```json
{
  "status": 400,
  "message": "Requestor company does not have enough cash",
  "timestamp": "2026-01-07T13:50:00"
}
```

---

## 6. JavaScript/React Examples

### Login and Store Token
```javascript
const login = async (username, password) => {
  const response = await fetch('http://localhost:8080/api/v1/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ username, password }),
  });
  
  const data = await response.json();
  localStorage.setItem('token', data.token);
  localStorage.setItem('companyId', data.companyId);
  localStorage.setItem('companyName', data.companyName);
  
  return data;
};
```

### Get Balance
```javascript
const getBalance = async () => {
  const token = localStorage.getItem('token');
  
  const response = await fetch('http://localhost:8080/api/v1/account/balance', {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return await response.json();
};
```

### Create Request
```javascript
const createRequest = async (requestData) => {
  const token = localStorage.getItem('token');
  
  const response = await fetch('http://localhost:8080/api/v1/requests/new', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(requestData),
  });
  
  return await response.json();
};

// Usage
await createRequest({
  targetCompanyId: 2,
  price: 55.00,
  quantity: 100,
  reason: "Quarterly offset",
  type: "BUY"
});
```

### Accept Request
```javascript
const acceptRequest = async (requestId) => {
  const token = localStorage.getItem('token');
  
  const response = await fetch(
    `http://localhost:8080/api/v1/requests/${requestId}/status`,
    {
      method: 'PATCH',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ status: 'ACCEPTED' }),
    }
  );
  
  return await response.json();
};
```

---

## 7. Testing Tips

1. **Use jq for pretty JSON output:**
   ```bash
   curl ... | jq
   ```

2. **Save token to variable:**
   ```bash
   TOKEN=$(curl -s ... | jq -r '.token')
   ```

3. **Test with different companies:**
   - Login as different companies to test the full workflow
   - Create requests between companies
   - Accept/reject from the receiving company's perspective

4. **Check balances before and after:**
   - Always verify balance changes after accepting requests
   - Ensure transaction logic is working correctly

5. **Test error cases:**
   - Try to edit someone else's request
   - Try to accept with insufficient balance
   - Try to access endpoints without token

---

**Happy Testing! 🚀**

