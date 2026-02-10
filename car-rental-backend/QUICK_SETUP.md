# 🚀 Quick Setup Guide - Complete Database Setup

## 📋 **Setup Order (IMPORTANT!)**

Follow these steps in order:

---

## **Step 1: Create Database & Tables**
Run in MySQL Workbench:
```sql
database_setup.sql
```

---

## **Step 2: Create Users via Postman**

**⚠️ IMPORTANT: Create users FIRST before running sample_data.sql**

### **2.1 Create Manager (ONLY ONE!)**
Use Postman:
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/auth/register`
- **Body:**
```json
{
  "name": "Ali Manager",
  "email": "ali@manager.com",
  "phone": "0599999999",
  "password": "password123",
  "role": "manager"
}
```

### **2.2 Create Employees (3)**
Use Postman (see `POSTMAN_SETUP.md` for all requests):
- `mohammed@employee.com` / `password123`
- `fatima@employee.com` / `password123`
- `youssef@employee.com` / `password123`

### **2.3 Create Customers (5)**
Use Postman (see `POSTMAN_SETUP.md` for all requests):
- `ahmed@customer.com` / `password123`
- `sara@customer.com` / `password123`
- `omar@customer.com` / `password123`
- `layla@customer.com` / `password123`
- `khalid@customer.com` / `password123`

---

## **Step 3: Run Sample Data SQL**
After creating all users, run in MySQL Workbench:
```sql
sample_data.sql
```

This will:
- ✅ Add locations
- ✅ Link employees to users
- ✅ Add cars
- ✅ Create wallets for customers

---

## **Step 4: Manager Can Add More Cars**

After logging in as manager (`ali@manager.com`), you can add cars via:

### **Option A: Postman**
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/cars`
- **Headers:** 
  - `Content-Type: application/json`
  - `Authorization: Bearer YOUR_MANAGER_TOKEN`
- **Body:**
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

### **Option B: Flutter App**
- Login as manager
- Navigate to "Manage Cars" screen
- Add new cars through the UI

---

## 🔐 **Login Credentials**

**Manager (Only One):**
- `ali@manager.com` / `password123`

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

## ✅ **Verification**

After setup, verify in MySQL:
```sql
-- Check manager (should be only 1)
SELECT COUNT(*) AS ManagerCount FROM users WHERE role = 'manager';

-- Check all users
SELECT name, email, role FROM users ORDER BY role;

-- Check employees linked
SELECT u.name, u.email, e.job_title 
FROM users u 
INNER JOIN employees e ON u.id = e.user_id;

-- Check cars
SELECT brand, model, plate_number, status FROM cars;
```

---

## 🎯 **Summary**

1. ✅ Run `database_setup.sql`
2. ✅ Create users via Postman (see `POSTMAN_SETUP.md`)
3. ✅ Run `sample_data.sql`
4. ✅ Start backend: `mvn spring-boot:run`
5. ✅ Start Flutter app: `flutter run`
6. ✅ Login as manager and add more cars if needed!

---

## 📝 **Important Notes**

- ⚠️ **Only ONE manager** should exist
- ✅ Manager can add/edit/delete cars via `/api/cars` endpoint
- ✅ All passwords are hashed automatically by backend
- ✅ Create users FIRST, then run sample_data.sql
- ✅ Manager token needed for adding cars

Your car rental system is ready! 🚗✨
