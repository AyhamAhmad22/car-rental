# How to Get JWT Token for Employee

## Method 1: Login via Postman (Recommended)

### Step 1: Login as Employee

**Request:**
```
POST http://localhost:8080/api/auth/login
Headers:
  Content-Type: application/json
Body (JSON):
{
  "email": "mohammed@employee.com",
  "password": "password123"
}
```

### Step 2: Copy the Token

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtb2hhbW1lZEBlbXBsb3llZS5jb20iLCJyb2xlIjoiZW1wbG95ZWUiLCJ1c2VySWQiOjIsImlhdCI6MTYzODk2NzIwMCwiZXhwIjoxNjM5MDUzNjAwfQ.xxxxx",
  "user": {
    "id": 2,
    "name": "Mohammed Saleh",
    "email": "mohammed@employee.com",
    "role": "employee"
  }
}
```

**Copy the `token` value** (the long string starting with `eyJ...`)

### Step 3: Use Token in Assignment Endpoint

**Request:**
```
POST http://localhost:8080/api/bookings/assign-employees
Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtb2hhbW1lZEBlbXBsb3llZS5jb20iLCJyb2xlIjoiZW1wbG95ZWUiLCJ1c2VySWQiOjIsImlhdCI6MTYzODk2NzIwMCwiZXhwIjoxNjM5MDUzNjAwfQ.xxxxx
```

---

## Method 2: Login via Flutter App

### Step 1: Login in Flutter App

1. Open Flutter app
2. Enter credentials:
   - Email: `mohammed@employee.com`
   - Password: `password123`
3. Click "Login"

### Step 2: Get Token from SharedPreferences

The token is stored in Flutter's SharedPreferences. You can:

**Option A: Check Flutter Console**
- Look for logs showing the token after login
- Or add a debug print in the login code

**Option B: Use Flutter DevTools**
- Open Flutter DevTools
- Check SharedPreferences
- Look for key: `auth_token` or `token`

**Option C: Add Debug Code**
Add this temporarily to see the token:
```dart
// In your login success handler
final token = await storageService.getToken();
print('Token: $token');
```

### Step 3: Copy Token and Use in Postman

Copy the token from console/logs and use it in Postman as shown in Method 1.

---

## Method 3: Use Any User's Token (Manager/Employee)

Since the assignment endpoint doesn't check role (yet), you can use **any logged-in user's token**:

### Login as Manager:
```
POST http://localhost:8080/api/auth/login
Body:
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

Copy the token and use it in the assignment endpoint.

---

## Quick Steps Summary

1. **Login via Postman:**
   ```
   POST http://localhost:8080/api/auth/login
   Body: {"email": "mohammed@employee.com", "password": "password123"}
   ```

2. **Copy token** from response

3. **Use token in assignment:**
   ```
   POST http://localhost:8080/api/bookings/assign-employees
   Headers: Authorization: Bearer {paste_token_here}
   ```

---

## Complete Example (Postman)

### Request 1: Login
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "mohammed@employee.com",
  "password": "password123"
}
```

### Response 1:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {...}
}
```

### Request 2: Create Employee Records (if needed)
```
POST http://localhost:8080/api/bookings/create-employee-records
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Request 3: Assign Employees
```
POST http://localhost:8080/api/bookings/assign-employees
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Troubleshooting

### Token Expired?
- Tokens expire after a certain time
- Just login again to get a new token

### Invalid Token?
- Make sure you copied the entire token (it's very long)
- Make sure there are no spaces
- Make sure you're using `Bearer ` (with space) before the token

### Can't Login?
- Verify employee exists:
  ```sql
  SELECT * FROM users WHERE email = 'mohammed@employee.com';
  ```
- Verify password is correct
- Check backend is running on port 8080
