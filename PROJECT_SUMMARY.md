# Order Management System - Project Summary

## 🎯 Project Overview

This is a complete **microservices-based Order Management System** built with Spring Boot, Kafka, and JWT authentication. The system demonstrates event-driven architecture with three microservices that communicate through Apache Kafka.

## 🏗️ Architecture

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Order     │    │  Payment    │    │Notification │
│  Service    │───▶│  Service    │───▶│  Service    │
│  (8081)     │    │  (8082)     │    │  (8083)     │
└─────────────┘    └─────────────┘    └─────────────┘
       │                   │                   │
       ▼                   ▼                   ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  Order DB   │    │ Payment DB  │    │Notification │
│             │    │             │    │     DB      │
└─────────────┘    └─────────────┘    └─────────────┘
```

## 🚀 Features Implemented

### ✅ Core Features
- **Order Management**: Create, retrieve, and manage orders
- **Payment Processing**: Automatic payment processing with success/failure simulation
- **Notification System**: Email notifications for payment results
- **JWT Authentication**: Secure API access with JWT tokens
- **Event-Driven Communication**: Kafka-based inter-service communication
- **Database Per Service**: Separate PostgreSQL databases for each service
- **API Documentation**: Swagger/OpenAPI documentation for all services

### ✅ Technical Features
- **Microservices Architecture**: Three independent services
- **Event Sourcing**: Kafka events for order and payment processing
- **RESTful APIs**: Complete CRUD operations for all entities
- **Data Validation**: Input validation using Bean Validation
- **Error Handling**: Comprehensive error handling and logging
- **Docker Support**: Complete containerization with Docker Compose
- **Monitoring**: Kafka UI for event monitoring

## 📁 Project Structure

```
Order_Management/
├── common/                     # Shared DTOs and constants
│   ├── src/main/java/com/ordermanagement/common/
│   │   ├── dto/               # Data Transfer Objects
│   │   ├── event/             # Kafka events
│   │   └── constants/         # Enums and constants
│   └── pom.xml
├── order-service/              # Order management microservice
│   ├── src/main/java/com/ordermanagement/orderservice/
│   │   ├── controller/        # REST controllers
│   │   ├── entity/           # JPA entities
│   │   ├── repository/       # Data access layer
│   │   ├── service/          # Business logic
│   │   └── security/         # JWT authentication
│   ├── src/main/resources/
│   │   └── application.yml   # Configuration
│   ├── Dockerfile
│   └── pom.xml
├── payment-service/            # Payment processing microservice
├── notification-service/       # Notification microservice
├── docker-compose.yml         # Infrastructure setup
├── test-api.bat              # Windows test script
├── test-api.sh               # Linux/Mac test script
└── README.md                 # Comprehensive documentation
```

## 🔧 Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.1.0** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **Spring Kafka** - Event streaming
- **PostgreSQL** - Database
- **JWT** - Token-based authentication

### Infrastructure
- **Docker & Docker Compose** - Containerization
- **Apache Kafka** - Message broker
- **Zookeeper** - Kafka coordination
- **Kafka UI** - Event monitoring

### Development Tools
- **Maven** - Build tool
- **Lombok** - Code generation
- **Swagger/OpenAPI** - API documentation
- **JUnit** - Testing framework

## 🔄 Event Flow

1. **User Authentication**
   - User logs in via `/api/auth/login`
   - Receives JWT token for API access

2. **Order Creation**
   - User creates order via `/api/orders`
   - Order Service validates and saves order
   - Publishes "Order Created" event to Kafka

3. **Payment Processing**
   - Payment Service consumes order event
   - Processes payment (simulated with 90% success rate)
   - Saves payment record
   - Publishes "Payment Processed" event

4. **Notification**
   - Notification Service consumes payment event
   - Sends email notification based on payment result
   - Logs notification details

## 🛠️ Setup Instructions

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Git

### Quick Start
```bash
# Clone and navigate
git clone <repository-url>
cd Order_Management

# Start all services
docker-compose up -d

# Wait for services to start (2-3 minutes)
docker-compose ps

# Test the application
test-api.bat  # Windows
./test-api.sh # Linux/Mac
```

### Access Points
- **Order Service**: http://localhost:8081
- **Payment Service**: http://localhost:8082
- **Notification Service**: http://localhost:8083
- **Kafka UI**: http://localhost:8080
- **API Documentation**: http://localhost:8081/swagger-ui.html

## 🧪 Testing

### Manual Testing
```bash
# 1. Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"password"}'

# 2. Create Order (use JWT token from step 1)
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "customerId": "123",
    "customerName": "John Doe",
    "customerEmail": "john.doe@example.com",
    "items": [
      {"productId": "prod1", "productName": "Laptop", "quantity": 1, "price": 999.99}
    ],
    "totalAmount": 999.99
  }'
```

### Automated Testing
- Use the provided test scripts (`test-api.bat` or `test-api.sh`)
- Scripts test the complete flow: login → create order → check payments → check notifications

## 📊 Monitoring

### Kafka UI
- Access: http://localhost:8080
- Monitor topics: `orders`, `payments`, `notifications`
- View message flow and consumer groups

### Application Logs
```bash
# View all logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f order-service
docker-compose logs -f payment-service
docker-compose logs -f notification-service
```

## 🔒 Security

### Authentication
- JWT-based authentication for Order Service
- Username: `user`, Password: `password`
- Admin user: `admin`, Password: `admin`

### API Security
- All sensitive endpoints require JWT token
- Password encryption using BCrypt
- Stateless authentication

## 🚀 Deployment

### Docker Deployment
```bash
# Build and start all services
docker-compose up -d

# Scale services if needed
docker-compose up -d --scale order-service=2
```

### Local Development
```bash
# Start infrastructure only
docker-compose up -d postgres kafka zookeeper kafka-ui

# Run services locally
cd order-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
```

## 📈 Scalability Features

- **Database Per Service**: Independent data storage
- **Event-Driven Architecture**: Loose coupling between services
- **Containerization**: Easy scaling with Docker
- **Stateless Services**: Horizontal scaling support
- **Message Queuing**: Reliable event processing

## 🔧 Configuration

### Environment Variables
- Database URLs: Configured in `application.yml`
- Kafka settings: Bootstrap servers and topics
- JWT settings: Secret key and expiration

### Database Setup
- Automatic schema creation via Hibernate
- Separate databases for each service
- Connection pooling and optimization

## 🐛 Troubleshooting

### Common Issues
1. **Services not starting**: Check Docker and port availability
2. **Database connection**: Wait for PostgreSQL to fully start
3. **Kafka connection**: Wait for Zookeeper and Kafka to start
4. **JWT issues**: Verify username/password and token format

### Debug Commands
```bash
# Check service status
docker-compose ps

# View logs
docker-compose logs -f

# Restart services
docker-compose restart

# Clean start
docker-compose down && docker-compose up -d
```

## 🎯 Future Enhancements

### Potential Improvements
- **API Gateway**: Centralized routing and load balancing
- **Service Discovery**: Eureka or Consul integration
- **Circuit Breaker**: Resilience patterns with Hystrix
- **Distributed Tracing**: Zipkin or Jaeger integration
- **Metrics**: Prometheus and Grafana monitoring
- **CI/CD**: Automated testing and deployment
- **Kubernetes**: Container orchestration
- **Message Persistence**: Kafka topic retention policies

## 📝 Conclusion

This Order Management System demonstrates a complete microservices architecture with:

✅ **Event-driven communication** via Kafka  
✅ **Secure authentication** with JWT  
✅ **Database per service** pattern  
✅ **Containerized deployment** with Docker  
✅ **Comprehensive API documentation**  
✅ **Complete testing scripts**  
✅ **Production-ready configuration**  

The system is ready for development, testing, and can be extended for production use with additional monitoring, security, and scalability features. 