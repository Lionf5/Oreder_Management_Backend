# Troubleshooting Guide

## Common Issues and Solutions

### 1. Docker Authentication Error
**Error:** `authentication required - email must be verified before using account`

**Solution:**
```bash
# Login to Docker Hub
docker login

# Or use alternative images (already fixed in docker-compose.yml)
```

### 2. Port Already in Use
**Error:** `port is already allocated`

**Solution:**
```bash
# Check what's using the port
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083
netstat -ano | findstr :5432
netstat -ano | findstr :9092

# Stop the process or change ports in docker-compose.yml
```

### 3. Docker Desktop Not Running
**Error:** `Cannot connect to the Docker daemon`

**Solution:**
1. Start Docker Desktop
2. Wait for it to fully initialize
3. Try again

### 4. Insufficient Memory
**Error:** `Out of memory` or containers keep restarting

**Solution:**
1. Increase Docker Desktop memory allocation (8GB+ recommended)
2. Close other applications
3. Restart Docker Desktop

### 5. Services Not Starting
**Symptoms:** Services show as "Exited" or "Restarting"

**Solution:**
```bash
# Check logs
docker-compose logs

# Check specific service logs
docker-compose logs order-service
docker-compose logs payment-service
docker-compose logs notification-service
docker-compose logs kafka
docker-compose logs postgres
```

### 6. Database Connection Issues
**Error:** `Connection refused` or `Database not found`

**Solution:**
1. Wait for PostgreSQL to fully start (2-3 minutes)
2. Check if database exists:
   ```bash
   docker-compose exec postgres psql -U postgres -c "\l"
   ```

### 7. Kafka Connection Issues
**Error:** `Connection to node -1 could not be established`

**Solution:**
1. Wait for Kafka to fully start (2-3 minutes)
2. Check Kafka status:
   ```bash
   docker-compose logs kafka
   ```

### 8. JWT Token Issues
**Error:** `Login failed` in test-api.bat

**Solution:**
1. Wait for order-service to fully start
2. Check if service is responding:
   ```bash
   curl http://localhost:8081/actuator/health
   ```

## Quick Commands

### Start Services
```bash
# Use the new start script
start-services.bat

# Or manually
docker-compose up -d
```

### Stop Services
```bash
docker-compose down
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f order-service
```

### Check Status
```bash
docker-compose ps
```

### Restart Services
```bash
docker-compose restart
```

### Clean Start
```bash
# Stop and remove everything
docker-compose down -v

# Start fresh
docker-compose up -d
```

## Service URLs

- **Order Service API:** http://localhost:8081
- **Payment Service API:** http://localhost:8082  
- **Notification Service API:** http://localhost:8083
- **Kafka UI:** http://localhost:8080
- **PostgreSQL:** localhost:5432

## Default Credentials

- **Username:** user
- **Password:** password

## Testing

Run the test script after services are up:
```bash
test-api.bat
``` 