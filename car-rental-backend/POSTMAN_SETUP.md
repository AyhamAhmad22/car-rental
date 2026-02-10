# Postman Setup Guide - Create All Users

## 🚀 **Quick Setup**

Use these Postman requests to create all users. The backend will automatically hash passwords with BCrypt.

---

## 📋 **1. CREATE MANAGER (Only One)**

**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "name": "Ali Manager",
  "email": "ali@manager.com",
  "phone": "0599999999",
  "password": "password123",
  "role": "manager"
}
```

**Expected Response (201):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Ali Manager",
    "email": "ali@manager.com",
    "phone": "0599999999",
    "role": "manager",
    "isActive": true
  }
}
```

---

## 👥 **2. CREATE EMPLOYEES**

### **Employee 1:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Mohammed Saleh",
  "email": "mohammed@employee.com",
  "phone": "0596666666",
  "password": "password123",
  "role": "employee"
}
```

### **Employee 2:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Fatima Nasser",
  "email": "fatima@employee.com",
  "phone": "0597777777",
  "password": "password123",
  "role": "employee"
}
```

### **Employee 3:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Youssef Abed",
  "email": "youssef@employee.com",
  "phone": "0598888888",
  "password": "password123",
  "role": "employee"
}
```

---

## 👤 **3. CREATE CUSTOMERS**

### **Customer 1:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Ahmed Ali",
  "email": "ahmed@customer.com",
  "phone": "0591111111",
  "password": "password123",
  "role": "customer"
}
```

### **Customer 2:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Sara Mohammed",
  "email": "sara@customer.com",
  "phone": "0592222222",
  "password": "password123",
  "role": "customer"
}
```

### **Customer 3:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Omar Hassan",
  "email": "omar@customer.com",
  "phone": "0593333333",
  "password": "password123",
  "role": "customer"
}
```

### **Customer 4:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Layla Ibrahim",
  "email": "layla@customer.com",
  "phone": "0594444444",
  "password": "password123",
  "role": "customer"
}
```

### **Customer 5:**
**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/register`

**Body:**
```json
{
  "name": "Khalid Mahmoud",
  "email": "khalid@customer.com",
  "phone": "0595555555",
  "password": "password123",
  "role": "customer"
}
```

---

## 🚗 **4. MANAGER CAN ADD CARS**

After logging in as manager, use the token to add cars:

**Method:** `POST`  
**URL:** `http://localhost:8080/api/cars`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer YOUR_TOKEN_HERE
```

**Body (Example Car):**
```json
{
  "brand": "Toyota",
  "model": "Camry",
  "year": 2023,
  "type": "Sedan",
  "plateNumber": "ABC-1234",
  "dailyPrice": 50.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

**More Car Examples:**

**SUV:**
```json
{
  "brand": "Honda",
  "model": "CR-V",
  "year": 2023,
  "type": "SUV",
  "plateNumber": "XYZ-5678",
  "dailyPrice": 70.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

**Luxury SUV:**
```json
{
  "brand": "BMW",
  "model": "X5",
  "year": 2022,
  "type": "SUV",
  "plateNumber": "BMW-9999",
  "dailyPrice": 120.00,
  "status": "available",
  "seats": 7,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

**Hatchback:**
```json
{
  "brand": "Kia",
  "model": "Picanto",
  "year": 2023,
  "type": "Hatchback",
  "plateNumber": "KIA-1111",
  "dailyPrice": 35.00,
  "status": "available",
  "seats": 5,
  "transmission": "manual",
  "fuelType": "gasoline"
}
```

---

## 🔐 **Login Credentials (After Creating Users)**

**Manager:**
- Email: `ali@manager.com`
- Password: `password123`

**Employees:**
- `mohammed@employee.com` / `password123`
- `fatima@employee.com` / `password123`
- `youssef@employee.com` / `password123`

**Customers:**
- `ahmed@customer.com` / `password123`
- `sara@customer.com` / `password123`
- `omar@customer.com` / `password123`
- `layla@customer.com` / `password123`
- `khalid@customer.com` / `password123`

---

## 📝 **Car Types Available:**
- `SUV`
- `Sedan`
- `Hatchback`
- `Coupe`
- `Van`
- `Pickup`

## 📝 **Car Status:**
- `available`
- `unavailable`
- `maintenance`

## 📝 **Transmission:**
- `automatic`
- `manual`

## 📝 **Fuel Type:**
- `gasoline`
- `diesel`
- `hybrid`
- `electric`

---

## ✅ **Quick Test Steps:**

1. **Start Backend:** `mvn spring-boot:run`
2. **Create Manager** (use Postman request #1)
3. **Login as Manager** in Flutter app
4. **Add Cars** using Postman (request #4) with manager's token
5. **Create Employees** (use Postman requests #2)
6. **Create Customers** (use Postman requests #3)
7. **Test the app!** 🚗✨

---

## 🎯 **Important Notes:**

- ✅ **Only ONE manager** should exist in the system
- ✅ Manager can add/edit/delete cars via `/api/cars` endpoint
- ✅ All passwords are automatically hashed by backend
- ✅ Use the token from registration/login response for authenticated requests
- ✅ Manager token is needed to add cars
