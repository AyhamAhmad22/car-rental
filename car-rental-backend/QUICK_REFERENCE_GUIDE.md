# 🚗 Car Rental System - Quick Reference Guide

## 👤 CUSTOMER - What They Can Do

| Feature | Endpoint | Description |
|---------|----------|-------------|
| **Browse Cars** | `GET /api/cars` | View all available cars, search, filter |
| **View Car Details** | `GET /api/cars/{id}` | See full car information |
| **Add Favorite** | `POST /api/favorites/{carId}` | Save car to favorites |
| **Remove Favorite** | `DELETE /api/favorites/{carId}` | Remove from favorites |
| **View Favorites** | `GET /api/favorites` | See all favorite cars |
| **Check Favorite** | `GET /api/favorites/{carId}/check` | Check if car is favorite |
| **Create Booking** | `POST /api/bookings` | Create new rental booking |
| **View Own Bookings** | `GET /api/bookings?customerId={id}` | See only their bookings |
| **View Booking Details** | `GET /api/bookings/{id}` | See full booking info |
| **Get Profile** | `GET /api/users/me` | View own profile |
| **Update Profile** | `PUT /api/users/me` | Update name, email, phone |

### ❌ Customer CANNOT:
- Update booking status
- View other customers' bookings
- Access employee management
- View statistics
- Upload car images

---

## 👨‍💼 EMPLOYEE - What They Can Do

| Feature | Endpoint | Description |
|---------|----------|-------------|
| **View Assigned Bookings** | `GET /api/bookings/employee?employeeId={id}` | See bookings assigned to them |
| **Update Booking Status** | `PATCH /api/bookings/{id}/status` | Change booking status |
| **Browse Cars** | `GET /api/cars` | View cars (for reference) |
| **Get Profile** | `GET /api/users/me` | View own profile |
| **Update Profile** | `PUT /api/users/me` | Update own profile |

### ❌ Employee CANNOT:
- Create bookings
- View other employees' bookings
- Access favorites
- View statistics
- Manage employees
- Upload car images

### 🔄 Auto-Assignment Logic:
- When booking status → `confirmed` or `active`
- System finds employee with **least bookings**
- Automatically assigns that employee

---

## 👔 MANAGER - What They Can Do

| Feature | Endpoint | Description |
|---------|----------|-------------|
| **View All Bookings** | `GET /api/bookings` | See ALL bookings (no filter needed) |
| **Filter Bookings** | `GET /api/bookings?customerId={id}` | Filter by customer |
| **Filter Bookings** | `GET /api/bookings?employeeId={id}` | Filter by employee |
| **Filter Bookings** | `GET /api/bookings?status={status}` | Filter by status |
| **Update Any Booking** | `PATCH /api/bookings/{id}/status` | Update any booking status |
| **List Employees** | `GET /api/users/employees` | View all employees |
| **Create Employee** | `POST /api/users/employees` | Add new employee |
| **Update Employee** | `PUT /api/users/employees/{id}` | Modify employee info |
| **Delete Employee** | `DELETE /api/users/employees/{id}` | Remove employee (auto-reassigns bookings) |
| **View Statistics** | `GET /api/statistics` | Dashboard stats |
| **Upload Car Image** | `POST /api/cars/{id}/image` | Upload car image to Firebase |
| **Browse Cars** | `GET /api/cars` | View all cars |
| **Get Profile** | `GET /api/users/me` | View own profile |
| **Update Profile** | `PUT /api/users/me` | Update own profile |

### ❌ Manager CANNOT:
- Create bookings as customer (but can view all)
- Access favorites (customer-only)

---

## 🔐 Authentication

### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "user@example.com",
    "role": "customer"
  }
}
```

### Using Token
```http
Authorization: Bearer {token}
```

---

## 📊 Booking Status Flow

```
pending → confirmed → active → completed
            ↓
        cancelled
```

**Status Meanings:**
- **pending** - Customer created, waiting for confirmation
- **confirmed** - Employee/Manager confirmed booking
- **active** - Car is currently rented
- **completed** - Rental period ended
- **cancelled** - Booking was cancelled

**Auto-Assignment:**
- When status becomes `confirmed` or `active`
- System finds employee with least bookings
- Automatically assigns that employee

---

## 🚗 Car Status

- **available** - Can be rented
- **unavailable** - Not available for rent
- **maintenance** - Under maintenance

---

## 📋 Common Request Examples

### Customer Creates Booking
```http
POST /api/bookings
Authorization: Bearer {token}
Content-Type: application/json

{
  "customerId": 1,
  "carId": 5,
  "pickupDatetime": "2026-01-25T10:00:00",
  "returnDatetime": "2026-01-28T10:00:00",
  "totalDays": 3,
  "totalPrice": 450.00,
  "pickupLocationText": "Airport Terminal 1",
  "dropoffLocationText": "City Center"
}
```

### Employee Updates Status
```http
PATCH /api/bookings/123/status
Authorization: Bearer {token}
Content-Type: application/json

{
  "status": "confirmed"
}
```

### Manager Creates Employee
```http
POST /api/users/employees
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@employee.com",
  "password": "password123",
  "phone": "1234567890",
  "jobTitle": "Customer Service",
  "hireDate": "2026-01-01"
}
```

### Manager Uploads Car Image
```http
POST /api/cars/5/image
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [image file]
```

---

## 🔒 Security Rules

| Role | Can View | Can Modify | Restrictions |
|------|----------|------------|--------------|
| **Customer** | Own bookings only | Own bookings (create only) | Cannot update status |
| **Employee** | Assigned bookings only | Assigned bookings (status only) | Cannot create bookings |
| **Manager** | All bookings | All bookings | Full access |

---

## 📱 Frontend Navigation

### Customer (4 Tabs)
1. 🏠 **Home** → Car List
2. 📅 **My Bookings** → Own bookings
3. ❤️ **Favorites** → Favorite cars
4. 👤 **Profile** → Profile

### Employee (3 Tabs)
1. 📊 **Dashboard** → Assigned bookings
2. 🚗 **Cars** → Car list
3. 👤 **Profile** → Profile

### Manager (3 Tabs)
1. 📊 **Dashboard** → All bookings + Stats
2. 🚗 **Cars** → Car list + Image upload
3. 👤 **Profile** → Profile + Employee management

---

## ⚠️ Error Codes

| Code | Meaning | Solution |
|------|---------|----------|
| **401** | Unauthorized | Missing or invalid JWT token |
| **403** | Forbidden | Valid token but insufficient permissions |
| **404** | Not Found | Resource doesn't exist |
| **400** | Bad Request | Invalid request data |
| **500** | Server Error | Backend error |

---

## 🎯 Quick Tips

1. **JWT Token:** Always include in `Authorization: Bearer {token}` header
2. **Role Check:** Backend validates role from JWT token
3. **Data Isolation:** Customers only see their own data
4. **Auto-Assignment:** Employees auto-assigned when booking confirmed/active
5. **Employee Deletion:** Bookings auto-reassigned to employee with least bookings
6. **Firebase Images:** Optional - backend works without it
7. **Status Updates:** Only employees/managers can update booking status

---

**For detailed explanation, see `COMPLETE_SYSTEM_EXPLANATION.md`**
