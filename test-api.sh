#!/bin/bash

# Carbon Trading Service API Test Script
# This script tests all major endpoints of the API

BASE_URL="http://localhost:8080/api/v1"

echo "================================"
echo "Carbon Trading Service API Tests"
echo "================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Test 1: Login as DBS
echo -e "${BLUE}Test 1: Login as DBS${NC}"
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"dbs","password":"password123"}')

TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.token')
echo "Token: ${TOKEN:0:50}..."
echo ""

# Test 2: Get Balance
echo -e "${BLUE}Test 2: Get Account Balance${NC}"
curl -s -X GET "$BASE_URL/account/balance" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Test 3: Get My Requests (Outgoing)
echo -e "${BLUE}Test 3: Get My Requests (Outgoing)${NC}"
curl -s -X GET "$BASE_URL/requests/my" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Test 4: Get Incoming Requests
echo -e "${BLUE}Test 4: Get Incoming Requests${NC}"
curl -s -X GET "$BASE_URL/requests/incoming" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Test 5: Get Overdue Requests
echo -e "${BLUE}Test 5: Get Overdue Requests (Alerts)${NC}"
curl -s -X GET "$BASE_URL/requests/alerts" \
  -H "Authorization: Bearer $TOKEN" | jq
echo ""

# Test 6: Create New Request
echo -e "${BLUE}Test 6: Create New BUY Request${NC}"
NEW_REQUEST=$(curl -s -X POST "$BASE_URL/requests/new" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "targetCompanyId": 2,
    "price": 60.0,
    "quantity": 100,
    "reason": "Test request from script",
    "type": "BUY"
  }')
echo $NEW_REQUEST | jq
NEW_REQUEST_ID=$(echo $NEW_REQUEST | jq -r '.id')
echo ""

# Test 7: Update Request
if [ "$NEW_REQUEST_ID" != "null" ]; then
  echo -e "${BLUE}Test 7: Update Request${NC}"
  curl -s -X PUT "$BASE_URL/requests/$NEW_REQUEST_ID" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{
      "price": 62.0,
      "quantity": 120,
      "reason": "Updated test request"
    }' | jq
  echo ""
fi

# Test 8: Login as Tesla to accept the request
echo -e "${BLUE}Test 8: Login as Tesla${NC}"
TESLA_LOGIN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"tesla","password":"password123"}')

TESLA_TOKEN=$(echo $TESLA_LOGIN | jq -r '.token')
echo "Tesla Token: ${TESLA_TOKEN:0:50}..."
echo ""

# Test 9: Tesla views incoming requests
echo -e "${BLUE}Test 9: Tesla Views Incoming Requests${NC}"
curl -s -X GET "$BASE_URL/requests/incoming" \
  -H "Authorization: Bearer $TESLA_TOKEN" | jq
echo ""

# Test 10: Delete the test request (cleanup)
if [ "$NEW_REQUEST_ID" != "null" ]; then
  echo -e "${BLUE}Test 10: Delete Test Request (Cleanup)${NC}"
  curl -s -X DELETE "$BASE_URL/requests/$NEW_REQUEST_ID" \
    -H "Authorization: Bearer $TOKEN"
  echo -e "${GREEN}Request deleted${NC}"
  echo ""
fi

echo "================================"
echo -e "${GREEN}All tests completed!${NC}"
echo "================================"

