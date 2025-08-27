# API Gateway Routing Configuration

## 🚀 Overview

API Gateway (Port: 8080) serves as the single entry point for all client requests. It provides:

- **Centralized Authentication**: JWT token validation
- **Service Discovery**: Automatic service routing via Eureka
- **Load Balancing**: Distributes requests across service instances
- **CORS Support**: Cross-origin request handling
- **Request Enrichment**: Adds user context to downstream services

## 📋 Routing Rules

### Authentication Routes (No JWT Required)

| Method | Gateway Path | Target Service | Target Path | Description |
|--------|-------------|----------------|-------------|-------------|
| POST | `/api/auth/register` | auth-service | `/auth/register` | User registration |
| POST | `/api/auth/login` | auth-service | `/auth/login` | User login |
| GET | `/api/auth/health` | auth-service | `/auth/health` | Health check |

### Hotel Service Routes

#### Public Routes (No JWT Required)
| Method | Gateway Path | Target Service | Target Path | Description |
|--------|-------------|----------------|-------------|-------------|
| GET | `/api/hotels` | hotel-service | `/hotels` | List all hotels |
| GET | `/api/hotels/{id}` | hotel-service | `/hotels/{id}` | Get hotel details |
| GET | `/api/hotels/search` | hotel-service | `/hotels/search` | Search hotels |
| GET | `/api/hotels/health` | hotel-service | `/hotels/health` | Health check |

#### Protected Routes (JWT Required)
| Method | Gateway Path | Target Service | Target Path | Description |
|--------|-------------|----------------|-------------|-------------|
| POST | `/api/hotels` | hotel-service | `/hotels` | Create hotel |
| PUT | `/api/hotels/{id}` | hotel-service | `/hotels/{id}` | Update hotel |
| DELETE | `/api/hotels/{id}` | hotel-service | `/hotels/{id}` | Delete hotel |
| POST | `/api/hotels/rooms` | hotel-service | `/hotels/rooms` | Create room |
| GET | `/api/hotels/rooms/{id}` | hotel-service | `/hotels/rooms/{id}` | Get room details |
| PUT | `/api/hotels/rooms/{id}` | hotel-service | `/hotels/rooms/{id}` | Update room |
| DELETE | `/api/hotels/rooms/{id}` | hotel-service | `/hotels/rooms/{id}` | Delete room |

### Reservation Service Routes (JWT Required)

| Method | Gateway Path | Target Service | Target Path | Description |
|--------|-------------|----------------|-------------|-------------|
| POST | `/api/reservations` | reservation-service | `/reservations` | Create reservation |
| GET | `/api/reservations` | reservation-service | `/reservations` | List user reservations |
| GET | `/api/reservations/{id}` | reservation-service | `/reservations/{id}` | Get reservation details |
| PATCH | `/api/reservations/{id}/cancel` | reservation-service | `/reservations/{id}/cancel` | Cancel reservation |

### Notification Service Routes

| Method | Gateway Path | Target Service | Target Path | Description |
|--------|-------------|----------------|-------------|-------------|
| GET | `/api/notifications/health` | notification-service | `/notifications/health` | Health check |

### Gateway Management Routes

| Method | Gateway Path | Target | Description |
|--------|-------------|--------|-------------|
| GET | `/actuator/health` | Gateway | Gateway health check |
| GET | `/eureka/web` | Eureka Server | Service registry dashboard |
| GET | `/eureka/**` | Eureka Server | Eureka static resources |

## 🔐 JWT Authentication Filter

### How It Works
1. **Request Interception**: Filter intercepts requests to protected routes
2. **Token Extraction**: Extracts JWT token from `Authorization: Bearer <token>` header
3. **Token Validation**: Validates token signature and expiration
4. **User Context**: Adds user information to request headers for downstream services
5. **Request Forwarding**: Forwards authenticated request to target service

### Added Headers to Downstream Services
```
X-User-Id: <username>
X-User-Token: <jwt-token>
```

### Error Responses
```json
{
  "success": false,
  "message": "Missing or invalid Authorization header",
  "timestamp": "2024-03-15T10:30:00Z"
}
```

## 🌐 CORS Configuration

```yaml
globalcors:
  cors-configurations:
    '[/**]':
      allowedOriginPatterns: "*"
      allowedMethods: [GET, POST, PUT, DELETE, PATCH, OPTIONS]
      allowedHeaders: "*"
      allowCredentials: true
```

## 📊 Service Discovery

Gateway uses Eureka for service discovery:
- **Service Registration**: Services register with Eureka Server
- **Load Balancing**: `lb://service-name` for automatic load balancing
- **Health Checks**: Automatic service health monitoring
- **Failover**: Automatic failover to healthy instances

## 🧪 Testing Routes

Use the provided Postman collection to test all routes:

1. **Gateway Health Check**: Test gateway availability
2. **Authentication Flow**: Register → Login → Get JWT token
3. **Public Routes**: Test hotel listing without authentication
4. **Protected Routes**: Test hotel creation with JWT token
5. **JWT Filter**: Test authentication filter with invalid token

## 🚀 Usage Examples

### 1. Get JWT Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "password123"}'
```

### 2. Access Protected Route
```bash
curl -X POST http://localhost:8080/api/hotels \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{"name": "Grand Hotel", "address": "Istanbul", "starRating": 5}'
```

### 3. Access Public Route
```bash
curl -X GET http://localhost:8080/api/hotels
```

## 🔧 Configuration Files

- **Gateway Config**: `api-gateway/src/main/resources/application.yml`
- **JWT Filter**: `api-gateway/src/main/java/com/oteller/apigateway/filter/JwtAuthenticationFilter.java`
- **Main Application**: `api-gateway/src/main/java/com/oteller/apigateway/ApiGatewayApplication.java`

## 📈 Benefits

1. **Single Entry Point**: Simplified client integration
2. **Centralized Security**: JWT validation at gateway level
3. **Service Abstraction**: Clients don't need to know service locations
4. **Load Balancing**: Automatic request distribution
5. **Monitoring**: Centralized request logging and metrics
6. **CORS Handling**: Simplified cross-origin request management
