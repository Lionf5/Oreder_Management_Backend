# Order Management System

A microservices-based order management system built with Spring Boot, Kafka, and JWT authentication.

## Architecture Overview

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Order     │    │  Payment    │    │Notification │
│  Service    │───▶│  Service    │───▶│  Service    │
└─────────────┘    └─────────────┘    └─────────────┘
       │                   │                   │
       ▼                   ▼                   ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  Order DB   │    │ Payment DB  │    │Notification │
│             │    │             │    │     DB      │
└─────────────┘    └─────────────┘    └─────────────┘
```

## Services

1. **Order Service** - Handles order creation and validation
2. **Payment Service** - Processes payments based on order events
3. **Notification Service** - Sends notifications (email/SMS)

## Technology Stack

- **Java 17+**
- **Spring Boot 3**
- **Spring Security with JWT**
- **Apache Kafka** for event-driven communication
- **Spring Data JPA** for database operations
- **PostgreSQL** for data persistence
- **Docker & Docker Compose** for containerization
- **Swagger/OpenAPI** for API documentation

## Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Maven (optional, for local development)

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Order_Management
   ```

2. **Start all services using Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Wait for services to start (about 2-3 minutes)**
   ```bash
   # Check service status
   docker-compose ps
   ```

4. **Access the services**
   - Order Service: http://localhost:8081
   - Payment Service: http://localhost:8082
   - Notification Service: http://localhost:8083
   - Kafka UI: http://localhost:8080
   - PostgreSQL: localhost:5432

### API Documentation
- Order Service API: http://localhost:8081/swagger-ui.html
- Payment Service API: http://localhost:8082/swagger-ui.html
- Notification Service API: http://localhost:8083/swagger-ui.html

### Testing the Application

**Option 1: Using the provided test script**
```bash
# On Windows
test-api.bat

# On Linux/Mac
./test-api.sh
```

**Option 2: Manual testing with curl**

1. **Login to get JWT token**
   ```bash
   curl -X POST http://localhost:8081/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"user","password":"password"}'
   ```

2. **Create an order (replace <JWT_TOKEN> with the token from step 1)**
   ```bash
   curl -X POST http://localhost:8081/api/orders \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer <JWT_TOKEN>" \
     -d '{
       "customerId": "123",
       "customerName": "John Doe",
       "customerEmail": "john.doe@example.com",
       "shippingAddress": "123 Main St, City, State 12345",
       "items": [
         {"productId": "prod1", "productName": "Laptop", "description": "High-performance laptop", "quantity": 1, "price": 999.99},
         {"productId": "prod2", "productName": "Mouse", "description": "Wireless mouse", "quantity": 2, "price": 29.99}
       ],
       "totalAmount": 1059.97
     }'
   ```

3. **Check the flow**
   - Order will be created in Order Service
   - Payment Service will automatically process the payment
   - Notification Service will send email notifications
   - Check Kafka UI at http://localhost:8080 to see events

## Project Structure

```
Order_Management/
├── order-service/          # Order management microservice
├── payment-service/        # Payment processing microservice
├── notification-service/    # Notification microservice
├── common/                 # Shared DTOs and constants
├── docker-compose.yaml     # Docker Compose configuration
└── README.md              # This file
```

## API Endpoints

### Order Service (Port 8081)
- `POST /api/auth/login` - User authentication
- `POST /api/orders` - Create new order
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders` - Get all orders

### Payment Service (Port 8082)
- `GET /api/payments/{id}` - Get payment by ID
- `GET /api/payments` - Get all payments

### Notification Service (Port 8083)
- `POST /api/notifications` - Send notification
- `GET /api/notifications/{id}` - Get notification by ID
- `GET /api/notifications` - Get all notifications

## Development

### Building Individual Services
```bash
# Build all services
mvn clean install

# Or build individual services
cd order-service && mvn clean install
cd payment-service && mvn clean install
cd notification-service && mvn clean install
```

### Running Services Locally
```bash
# Start infrastructure services first
docker-compose up -d postgres kafka zookeeper kafka-ui

# Run services individually
cd order-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
```

### Database Setup
The application will automatically create the required databases:
- `order_db` - for Order Service
- `payment_db` - for Payment Service  
- `notification_db` - for Notification Service

### Kafka Topics
The following Kafka topics will be automatically created:
- `orders` - for order events
- `payments` - for payment events
- `notifications` - for notification events

## Testing

### Sample API Calls

1. **Login to get JWT token**
   ```bash
   curl -X POST http://localhost:8081/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"user","password":"password"}'
   ```

2. **Create an order**
   ```bash
   curl -X POST http://localhost:8081/api/orders \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer <JWT_TOKEN>" \
     -d '{
       "customerId": "123",
       "customerName": "John Doe",
       "customerEmail": "john.doe@example.com",
       "shippingAddress": "123 Main St, City, State 12345",
       "items": [
         {"productId": "prod1", "productName": "Laptop", "description": "High-performance laptop", "quantity": 1, "price": 999.99},
         {"productId": "prod2", "productName": "Mouse", "description": "Wireless mouse", "quantity": 2, "price": 29.99}
       ],
       "totalAmount": 1059.97
     }'
   ```

3. **Check order details**
   ```bash
   curl -X GET http://localhost:8081/api/orders/1 \
     -H "Authorization: Bearer <JWT_TOKEN>"
   ```

4. **Check payments for order**
   ```bash
   curl -X GET http://localhost:8082/api/payments/order/1
   ```

5. **Check notifications for order**
   ```bash
   curl -X GET http://localhost:8083/api/notifications/order/1
   ```

## Monitoring

- **Kafka UI**: http://localhost:8080 (Kafka topics and messages)
- **Application Logs**: Check Docker logs for each service
  ```bash
  # View logs for all services
  docker-compose logs -f
  
  # View logs for specific service
  docker-compose logs -f order-service
  docker-compose logs -f payment-service
  docker-compose logs -f notification-service
  ```

## Troubleshooting

### Common Issues

1. **Services not starting**
   - Check if Docker and Docker Compose are installed
   - Ensure ports 8081, 8082, 8083, 8080, 5432, 9092 are available
   - Run `docker-compose down` and then `docker-compose up -d`

2. **Database connection issues**
   - Wait for PostgreSQL to fully start (about 30 seconds)
   - Check if databases are created automatically

3. **Kafka connection issues**
   - Wait for Zookeeper and Kafka to fully start (about 1-2 minutes)
   - Check Kafka UI at http://localhost:8080

4. **JWT authentication issues**
   - Ensure you're using the correct username/password: `user`/`password`
   - Check that the JWT token is included in the Authorization header

## Security

- JWT-based authentication for Order Service
- All sensitive endpoints require valid JWT token
- Password encryption using BCrypt

## Event Flow

1. User authenticates and receives JWT token
2. User creates order with JWT token
3. Order Service validates order and saves to database
4. Order Service publishes "Order Created" event to Kafka
5. Payment Service consumes event and processes payment
6. Payment Service saves payment details and triggers notification
7. Notification Service sends email/SMS notification

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License. 