@echo off
echo === Order Management System API Test ===
echo.

REM Wait for services to be ready
echo Waiting for services to be ready...
timeout /t 30 /nobreak > nul

REM Test 1: Login to get JWT token
echo 1. Testing Authentication...
curl -s -X POST http://localhost:8081/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"user\",\"password\":\"password\"}" > login_response.json

if %errorlevel% equ 0 (
    echo ✓ Login successful
    for /f "tokens=2 delims=:," %%a in ('findstr "token" login_response.json') do set JWT_TOKEN=%%a
    set JWT_TOKEN=%JWT_TOKEN:"=%
    echo JWT Token: %JWT_TOKEN:~0,50%...
) else (
    echo ✗ Login failed
    exit /b 1
)

echo.

REM Test 2: Create an order
echo 2. Creating an order...
curl -s -X POST http://localhost:8081/api/orders -H "Content-Type: application/json" -H "Authorization: Bearer %JWT_TOKEN%" -d "{\"customerId\":\"123\",\"customerName\":\"John Doe\",\"customerEmail\":\"john.doe@example.com\",\"shippingAddress\":\"123 Main St, City, State 12345\",\"items\":[{\"productId\":\"prod1\",\"productName\":\"Laptop\",\"description\":\"High-performance laptop\",\"quantity\":1,\"price\":999.99},{\"productId\":\"prod2\",\"productName\":\"Mouse\",\"description\":\"Wireless mouse\",\"quantity\":2,\"price\":29.99}],\"totalAmount\":1059.97}" > order_response.json

if %errorlevel% equ 0 (
    echo ✓ Order created successfully
    for /f "tokens=2 delims=:," %%a in ('findstr "\"id\":" order_response.json') do set ORDER_ID=%%a
    echo Order ID: %ORDER_ID%
) else (
    echo ✗ Order creation failed
    type order_response.json
)

echo.

REM Test 3: Get order details
echo 3. Getting order details...
curl -s -X GET http://localhost:8081/api/orders/%ORDER_ID% -H "Authorization: Bearer %JWT_TOKEN%" > order_details.json
type order_details.json

echo.

REM Test 4: Check payments
echo 4. Checking payments for order...
timeout /t 5 /nobreak > nul
curl -s -X GET http://localhost:8082/api/payments/order/%ORDER_ID% > payments.json
type payments.json

echo.

REM Test 5: Check notifications
echo 5. Checking notifications for order...
timeout /t 5 /nobreak > nul
curl -s -X GET http://localhost:8083/api/notifications/order/%ORDER_ID% > notifications.json
type notifications.json

echo.

REM Test 6: Get all orders
echo 6. Getting all orders...
curl -s -X GET http://localhost:8081/api/orders -H "Authorization: Bearer %JWT_TOKEN%" > all_orders.json
type all_orders.json

echo.

REM Test 7: Get all payments
echo 7. Getting all payments...
curl -s -X GET http://localhost:8082/api/payments > all_payments.json
type all_payments.json

echo.

REM Test 8: Get all notifications
echo 8. Getting all notifications...
curl -s -X GET http://localhost:8083/api/notifications > all_notifications.json
type all_notifications.json

echo.
echo === API Test Completed ===
echo.
echo Access points:
echo - Order Service API: http://localhost:8081/swagger-ui.html
echo - Payment Service API: http://localhost:8082/swagger-ui.html
echo - Notification Service API: http://localhost:8083/swagger-ui.html
echo - Kafka UI: http://localhost:8080
echo.
echo Sample JWT Token:
echo %JWT_TOKEN%

REM Clean up temporary files
del login_response.json order_response.json order_details.json payments.json notifications.json all_orders.json all_payments.json all_notifications.json 2>nul 