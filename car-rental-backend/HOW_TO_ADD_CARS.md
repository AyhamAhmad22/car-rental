# 🚗 How to Add Cars as Manager - Step by Step Guide

## 📋 **Step 1: Login as Manager to Get Token**

### **Option A: Using Postman (Recommended)**

**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhbGlAbWFuYWdlci5jb20iLCJyb2xlIjoibWFuYWdlciIsImlkIjoxfQ...",
  "user": {
    "id": 1,
    "name": "Ali Manager",
    "email": "ali@manager.com",
    "role": "manager"
  }
}
```

**📝 Copy the `token` value!** You'll need it in Step 2.

---

### **Option B: Using Flutter App**

1. Open Flutter app
2. Login with:
   - Email: `ali@manager.com`
   - Password: `password123`
3. The token is automatically saved in the app
4. **But for Postman, you still need to login via Postman to get the token**

---

## 📋 **Step 2: Add Car Using Token in Postman**

### **2.1 Create New Request**

1. Open Postman
2. Click **"New"** → **"HTTP Request"**
3. Set method to **`POST`**

### **2.2 Set URL**

```
http://localhost:8080/api/cars
```

### **2.3 Set Headers**

Go to **"Headers"** tab and add:

| Key | Value |
|-----|-------|
| `Content-Type` | `application/json` |
| `Authorization` | `Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...` |

**⚠️ Important:** 
- Replace `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...` with the **actual token** from Step 1
- Make sure there's a **space** between `Bearer` and the token

### **2.4 Set Body**

Go to **"Body"** tab:
1. Select **"raw"**
2. Select **"JSON"** from dropdown
3. Paste this JSON:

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

### **2.5 Send Request**

Click **"Send"** button

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "brand": "Toyota",
  "model": "Camry",
  "year": 2023,
  "type": "Sedan",
  "plateNumber": "ABC-1234",
  "dailyPrice": 50.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline",
  "imageUrl": null,
  "createdAt": "2024-01-24T10:00:00"
}
```

---

## 🎯 **Complete Example - All Steps Together**

### **Step 1: Login Request**

```
POST http://localhost:8080/api/auth/login

Headers:
Content-Type: application/json

Body:
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

**Copy the token from response!**

### **Step 2: Add Car Request**

```
POST http://localhost:8080/api/cars

Headers:
Content-Type: application/json
Authorization: Bearer PASTE_YOUR_TOKEN_HERE

Body:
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

---

## 📝 **More Car Examples**

### **Luxury SUV:**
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

### **Economy Hatchback:**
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

### **Luxury Sedan:**
```json
{
  "brand": "Mercedes",
  "model": "C-Class",
  "year": 2023,
  "type": "Sedan",
  "plateNumber": "MER-2222",
  "dailyPrice": 90.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline"
}
```

### **Hybrid SUV:**
```json
{
  "brand": "Toyota",
  "model": "RAV4",
  "year": 2023,
  "type": "SUV",
  "plateNumber": "TOY-3333",
  "dailyPrice": 65.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "hybrid"
}
```

---

## 🔧 **Field Reference**

### **Required Fields:**
- `brand` - String (e.g., "Toyota")
- `model` - String (e.g., "Camry")
- `year` - Integer (e.g., 2023)
- `type` - String: `SUV`, `Sedan`, `Hatchback`, `Coupe`, `Van`, `Pickup`
- `plateNumber` - String (must be unique)
- `dailyPrice` - Decimal (e.g., 50.00)
- `status` - String: `available`, `unavailable`, `maintenance`

### **Optional Fields:**
- `seats` - Integer (default: 5)
- `transmission` - String: `automatic`, `manual` (default: automatic)
- `fuelType` - String: `gasoline`, `diesel`, `hybrid`, `electric` (default: gasoline)
- `imageUrl` - String or null

---

## ⚠️ **Common Errors & Solutions**

### **Error 401 Unauthorized:**
- **Problem:** Token is missing or invalid
- **Solution:** 
  1. Login again to get a fresh token
  2. Make sure `Bearer` has a space before the token
  3. Check token is not expired

### **Error 400 Bad Request:**
- **Problem:** Missing required fields or invalid values
- **Solution:** Check all required fields are present and valid

### **Error 500 Internal Server Error:**
- **Problem:** Duplicate plate number or database issue
- **Solution:** Use a unique `plateNumber`

---

## ✅ **Quick Checklist**

- [ ] Backend is running (`mvn spring-boot:run`)
- [ ] Manager account exists (`ali@manager.com`)
- [ ] Login via Postman and copy token
- [ ] Set `Authorization: Bearer YOUR_TOKEN` header
- [ ] Set `Content-Type: application/json` header
- [ ] Add car JSON in body
- [ ] Click Send
- [ ] Check response (should be 201 Created)

---

## 🎯 **Alternative: Use Flutter App**

If you prefer using the Flutter app:

1. Login as manager (`ali@manager.com` / `password123`)
2. Navigate to **"Manage Cars"** screen
3. Click **"Add Car"** button
4. Fill in the form
5. Click **"Save"**

The app will automatically use your saved token! 🚗✨
