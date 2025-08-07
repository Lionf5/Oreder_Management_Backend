#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}=== Order Management System API Test ===${NC}"
echo ""

# Wait for services to be ready
echo -e "${YELLOW}Waiting for services to be ready...${NC}"
sleep 30

# Test 1: Login to get JWT token
echo -e "${YELLOW}1. Testing Authentication...${NC}"
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"password"}')

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Login successful${NC}"
    JWT_TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    echo "JWT Token: ${JWT_TOKEN:0:50}..."
else
    echo -e "${RED}✗ Login failed${NC}"
    exit 1
fi

echo ""

# Test 2: Create an order
echo -e "${YELLOW}2. Creating an order...${NC}"
ORDER_RESPONSE=$(curl -s -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "customerId": "123",
    "customerName": "John Doe",
    "customerEmail": "john.doe@example.com",
    "shippingAddress": "123 Main St, City, State 12345",
    "items": [
      {
        "productId": "prod1",
        "productName": "Laptop",
        "description": "High-performance laptop",
        "quantity": 1,
        "price": 999.99
      },
      {
        "productId": "prod2",
        "productName": "Mouse",
        "description": "Wireless mouse",
        "quantity": 2,
        "price": 29.99
      }
    ],
    "totalAmount": 1059.97
  }')

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Order created successfully${NC}"
    ORDER_ID=$(echo $ORDER_RESPONSE | grep -o '"id":[0-9]*' | cut -d':' -f2)
    echo "Order ID: $ORDER_ID"
else
    echo -e "${RED}✗ Order creation failed${NC}"
    echo "Response: $ORDER_RESPONSE"
fi

echo ""

# Test 3: Get order details
echo -e "${YELLOW}3. Getting order details...${NC}"
curl -s -X GET http://localhost:8081/api/orders/$ORDER_ID \
  -H "Authorization: Bearer $JWT_TOKEN" | jq '.'

echo ""

# Test 4: Check payments
echo -e "${YELLOW}4. Checking payments for order...${NC}"
sleep 5
curl -s -X GET http://localhost:8082/api/payments/order/$ORDER_ID | jq '.'

echo ""

# Test 5: Check notifications
echo -e "${YELLOW}5. Checking notifications for order...${NC}"
sleep 5
curl -s -X GET http://localhost:8083/api/notifications/order/$ORDER_ID | jq '.'

echo ""

# Test 6: Get all orders
echo -e "${YELLOW}6. Getting all orders...${NC}"
curl -s -X GET http://localhost:8081/api/orders \
  -H "Authorization: Bearer $JWT_TOKEN" | jq '.'

echo ""

# Test 7: Get all payments
echo -e "${YELLOW}7. Getting all payments...${NC}"
curl -s -X GET http://localhost:8082/api/payments | jq '.'

echo ""

# Test 8: Get all notifications
echo -e "${YELLOW}8. Getting all notifications...${NC}"
curl -s -X GET http://localhost:8083/api/notifications | jq '.'

echo ""
echo -e "${GREEN}=== API Test Completed ===${NC}"
echo ""
echo -e "${YELLOW}Access points:${NC}"
echo "- Order Service API: http://localhost:8081/swagger-ui.html"
echo "- Payment Service API: http://localhost:8082/swagger-ui.html"
echo "- Notification Service API: http://localhost:8083/swagger-ui.html"
echo "- Kafka UI: http://localhost:8080"
echo ""
echo -e "${YELLOW}Sample JWT Token:${NC}"
echo "$JWT_TOKEN" 