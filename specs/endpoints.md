# API Endpoints Specification

## Base URL
`http://localhost:8080`

---

## User Management API

### POST /api/users
Create a new user.

**Request**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "secret123",
  "fullName": "John Doe"
}
```

**Validation**:
- `username`: @NotNull, @Size(min=3, max=50)
- `email`: @NotNull, @Email
- `password`: @NotNull, @Size(min=6)
- `fullName`: @NotNull

**Response**: 201 Created
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "createdAt": "2026-02-05T00:00:00"
}
```

**Error**: 400 Bad Request if validation fails

---

### GET /api/users
List all users with pagination.

**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)
- `sort` (e.g., "username,asc")

**Response**: 200 OK
```json
{
  "content": [
    {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com",
      "fullName": "Administrator"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

---

### GET /api/users/{id}
Get user by ID.

**Response**: 200 OK
```json
{
  "id": 1,
  "username": "admin",
  "email": "admin@example.com",
  "fullName": "Administrator",
  "createdAt": "2026-02-05T00:00:00"
}
```

**Error**: 404 Not Found if user doesn't exist

---

### PUT /api/users/{id}
Update user.

**Request**:
```json
{
  "email": "newemail@example.com",
  "fullName": "New Name"
}
```

**Response**: 200 OK (updated user)

**Error**: 404 Not Found

---

### DELETE /api/users/{id}
Delete user (secured - requires ADMIN role).

**Authentication**: Basic Auth (admin/admin)

**Response**: 204 No Content

**Error**: 
- 401 Unauthorized (no auth)
- 403 Forbidden (not admin)
- 404 Not Found

---

## Order Management API

### POST /api/orders
Create a new order.

**Request**:
```json
{
  "userId": 1,
  "productName": "Laptop",
  "quantity": 2,
  "totalPrice": 2000.00
}
```

**Validation**:
- `userId`: @NotNull
- `productName`: @NotNull, @Size(max=255)
- `quantity`: @Min(1)
- `totalPrice`: @NotNull, @DecimalMin("0.01")

**Response**: 201 Created

---

### GET /api/orders
List orders with pagination and filtering.

**Query Parameters**:
- `page`, `size`, `sort` (pagination)
- `userId` (optional filter)
- `status` (optional: PENDING, COMPLETED, CANCELLED)

**Response**: 200 OK (paginated)

---

### GET /api/orders/{id}
Get order by ID with user details.

**Response**: 200 OK
```json
{
  "id": 1,
  "user": {
    "id": 1,
    "username": "john_doe"
  },
  "productName": "Laptop",
  "quantity": 2,
  "totalPrice": 2000.00,
  "status": "PENDING",
  "createdAt": "2026-02-05T00:00:00"
}
```

---

## Stream Features API (JDK Showcase)

### GET /api/stream/optionals
Demonstrate Optional API usage (JDK 8 vs 21 differences).

**Response**: 200 OK
```json
{
  "jdk8Patterns": {
    "orElse": "default value",
    "isPresent": true,
    "filter": "filtered value"
  },
  "jdk21Enhancements": {
    "or": "Would use Optional.or() in JDK 21",
    "stream": "Would use Optional.stream() in JDK 21"
  },
  "notes": "This endpoint shows JDK 8 patterns that improve in JDK 21"
}
```

---

### GET /api/stream/collections
Demonstrate collection processing (JDK 8 vs 21 differences).

**Query Parameter**: `size` (default: 10)

**Response**: 200 OK
```json
{
  "jdk8": {
    "method": "stream().collect(Collectors.toList())",
    "result": [1, 2, 3, 4, 5]
  },
  "jdk21": {
    "method": "Would use stream().toList() in JDK 21",
    "benefit": "More concise, returns immutable list"
  },
  "processing": {
    "filtered": [2, 4],
    "mapped": ["1", "2", "3", "4", "5"],
    "reduced": 15
  }
}
```

---

### GET /api/stream/text
Demonstrate String API enhancements (JDK 8 vs 21).

**Response**: 200 OK
```json
{
  "jdk8": {
    "concatenation": "Traditional string building",
    "trimming": "Manual whitespace handling"
  },
  "jdk21": {
    "textBlocks": "Would use text blocks in JDK 21",
    "repeat": "Would use String.repeat() in JDK 21",
    "isBlank": "Would use String.isBlank() in JDK 21"
  },
  "examples": {
    "repeated": "Ha-Ha-Ha-Ha-Ha",
    "cleaned": "no extra spaces"
  }
}
```

---

## Actuator Endpoints

### GET /actuator/health
Health check endpoint.

**Response**: 200 OK
```json
{
  "status": "UP"
}
```

---

### GET /actuator/info
Application info.

**Response**: 200 OK
```json
{
  "app": {
    "name": "Spring Boot 2 Migration Test",
    "version": "0.0.1-SNAPSHOT",
    "springBootVersion": "2.7.18",
    "javaVersion": "1.8"
  }
}
```

---

## Security

### Authentication
- **Type**: HTTP Basic Auth
- **Users**:
  - `user` / `password` (ROLE_USER)
  - `admin` / `admin` (ROLE_ADMIN)

### Authorization
- Public: `/actuator/health`, `/actuator/info`
- User: `/api/users`, `/api/orders`, `/api/stream/**`
- Admin: `DELETE /api/users/{id}`

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2026-02-05T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "must be a well-formed email address"
    }
  ]
}
```

### 404 Not Found
```json
{
  "timestamp": "2026-02-05T00:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 999"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2026-02-05T00:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required"
}
```

---

## Testing Endpoints

### Manual Testing
```bash
# Health check
curl http://localhost:8080/actuator/health

# Create user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"username":"test","email":"test@example.com","password":"secret","fullName":"Test User"}'

# List users
curl http://localhost:8080/api/users?page=0&size=10 -u user:password

# Stream features
curl http://localhost:8080/api/stream/optionals -u user:password

# Delete user (admin only)
curl -X DELETE http://localhost:8080/api/users/1 -u admin:admin
```
