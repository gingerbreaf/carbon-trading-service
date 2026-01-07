# Companies Quick Reference

This file contains information about all available test companies in the system.

## Test Companies

### 1. DBS Bank (ID: 1)
- **Username:** `dbs`
- **Password:** `password123`
- **Carbon Balance:** 5,000 tonnes
- **Cash Balance:** $100,000

### 2. Tesla Inc (ID: 2)
- **Username:** `tesla`
- **Password:** `password123`
- **Carbon Balance:** 3,000 tonnes
- **Cash Balance:** $250,000

### 3. Microsoft Corp (ID: 3)
- **Username:** `microsoft`
- **Password:** `password123`
- **Carbon Balance:** 7,500 tonnes
- **Cash Balance:** $500,000

### 4. Apple Inc (ID: 4)
- **Username:** `apple`
- **Password:** `password123`
- **Carbon Balance:** 4,200 tonnes
- **Cash Balance:** $350,000

### 5. Amazon (ID: 5)
- **Username:** `amazon`
- **Password:** `password123`
- **Carbon Balance:** 6,000 tonnes
- **Cash Balance:** $400,000

## Sample Requests Overview

When you start the application, the following requests are pre-loaded:

### Requests TO DBS Bank:
1. **Tesla wants to BUY** - 200 tonnes @ $55/tonne (2 days old)
2. **Microsoft wants to SELL** - 300 tonnes @ $52/tonne (5 days old)
3. **Amazon wants to SELL** - 500 tonnes @ $50/tonne (**OVERDUE - 10 days old**)

### Requests FROM DBS Bank:
1. **DBS wants to BUY from Apple** - 150 tonnes @ $58/tonne (1 day old)
2. **DBS wants to SELL to Tesla** - 100 tonnes @ $60/tonne (3 days old)

### Other Requests:
1. **Apple wants to BUY from Microsoft** - 250 tonnes @ $53.50/tonne (**OVERDUE - 8 days old**)
2. **Tesla wants to SELL to Amazon** - 180 tonnes @ $57/tonne (4 days old)

## Testing Scenarios

### Scenario 1: Accept a BUY Request
1. Login as **DBS**
2. View incoming requests
3. Accept Tesla's BUY request
4. **Result:** DBS loses 200 carbon, gains $11,000 cash
5. **Result:** Tesla gains 200 carbon, loses $11,000 cash

### Scenario 2: Accept a SELL Request
1. Login as **DBS**
2. View incoming requests
3. Accept Microsoft's SELL request
4. **Result:** DBS gains 300 carbon, loses $15,600 cash
5. **Result:** Microsoft loses 300 carbon, gains $15,600 cash

### Scenario 3: Create and Manage Your Own Request
1. Login as **DBS**
2. Create new BUY request to Tesla
3. Edit the request (change price/quantity)
4. Delete the request
5. View it's removed from your outgoing requests

### Scenario 4: Bulk Accept Requests
1. Login as **DBS**
2. Get all incoming request IDs
3. Use bulk-action endpoint to accept multiple at once
4. Verify balances updated correctly

### Scenario 5: Check Overdue Alerts
1. Login as **DBS**
2. Call `/requests/alerts` endpoint
3. Should see Amazon's SELL request (10 days old)
4. Login as **Microsoft**
5. Call `/requests/alerts` endpoint
6. Should see Apple's BUY request (8 days old)

## Quick Login Commands

```bash
# DBS
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dbs","password":"password123"}'

# Tesla
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tesla","password":"password123"}'

# Microsoft
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"microsoft","password":"password123"}'

# Apple
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"apple","password":"password123"}'

# Amazon
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"amazon","password":"password123"}'
```

## Company IDs for API Calls

When creating requests, use these company IDs:
- DBS Bank: `1`
- Tesla Inc: `2`
- Microsoft Corp: `3`
- Apple Inc: `4`
- Amazon: `5`

Example:
```json
{
  "targetCompanyId": 2,  // Send request to Tesla
  "price": 55.0,
  "quantity": 100,
  "reason": "Need carbon credits",
  "type": "BUY"
}
```

