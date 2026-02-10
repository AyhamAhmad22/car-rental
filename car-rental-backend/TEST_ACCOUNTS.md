# 🧪 Test Accounts for Abundant Use

## Three Main Test Accounts

Use these accounts repeatedly for testing your application:

---

## 👤 **CUSTOMER Account**

**Email:** `ahmed@customer.com`  
**Password:** `password123`  
**Role:** `customer`  
**Phone:** `0591111111`

**What Customer Can Do:**
- ✅ View available cars
- ✅ Add/remove favorites
- ✅ Create bookings
- ✅ View own bookings
- ✅ Update profile
- ❌ Cannot access employee management
- ❌ Cannot update booking status
- ❌ Cannot view other customers' bookings

---

## 👔 **MANAGER Account**

**Email:** `ali@manager.com`  
**Password:** `password123`  
**Role:** `manager`  
**Phone:** `0599999999`

**What Manager Can Do:**
- ✅ View all bookings
- ✅ View statistics/dashboard
- ✅ Manage employees (create, update, delete)
- ✅ Update booking status
- ✅ View any customer's bookings
- ✅ Manage cars (add, edit, delete)
- ❌ Cannot use favorites

---

## 👷 **EMPLOYEE Account**

**Email:** `mohammed@employee.com`  
**Password:** `password123`  
**Role:** `employee`  
**Phone:** `0596666666`

**What Employee Can Do:**
- ✅ View assigned bookings only
- ✅ Update booking status (assigned bookings only)
- ✅ View cars (read-only)
- ✅ View own profile
- ❌ Cannot use favorites
- ❌ Cannot view customer bookings
- ❌ Cannot manage employees
- ❌ Cannot view unassigned bookings

---

## 🔐 **Quick Login (Postman/API)**

### Login Endpoint:
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json
```

### Customer Login:
```json
{
  "email": "ahmed@customer.com",
  "password": "password123"
}
```

### Manager Login:
```json
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

### Employee Login:
```json
{
  "email": "mohammed@employee.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Ahmed Ali",
    "email": "ahmed@customer.com",
    "role": "customer"
  }
}
```

---

## 📱 **Using in Flutter App**

Simply use these credentials in your login screen:
- **Customer:** `ahmed@customer.com` / `password123`
- **Manager:** `ali@manager.com` / `password123`
- **Employee:** `mohammed@employee.com` / `password123`

---

## 🚀 **Create These Accounts (If Not Exist)**

If these accounts don't exist yet, create them via Postman:

### 1. Create Customer:
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "Ahmed Ali",
  "email": "ahmed@customer.com",
  "phone": "0591111111",
  "password": "password123",
  "role": "customer"
}
```

### 2. Create Manager:
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "Ali Manager",
  "email": "ali@manager.com",
  "phone": "0599999999",
  "password": "password123",
  "role": "manager"
}
```

### 3. Create Employee:
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "Mohammed Saleh",
  "email": "mohammed@employee.com",
  "phone": "0596666666",
  "password": "password123",
  "role": "employee"
}
```

**Note:** After creating the employee, you may need to create an employee record:
```
POST http://localhost:8080/api/bookings/create-employee-records
```
(This creates the employee record in the `employees` table)

---

## ✅ **Verify Accounts Exist**

Run this SQL in MySQL Workbench:
```sql
SELECT name, email, role, is_active 
FROM users 
WHERE email IN (
  'ahmed@customer.com',
  'ali@manager.com',
  'mohammed@employee.com'
)
ORDER BY role;
```

---

## 🎯 **Summary**

| Role | Email | Password | Use For |
|------|-------|----------|---------|
| **Customer** | `ahmed@customer.com` | `password123` | Testing customer features, bookings, favorites |
| **Manager** | `ali@manager.com` | `password123` | Testing admin features, employee management, statistics |
| **Employee** | `mohammed@employee.com` | `password123` | Testing employee features, assigned bookings |

**All passwords:** `password123` (easy to remember!)

---

## 🔄 **Alternative Accounts (If Needed)**

If you need more accounts:

**Additional Customers:**
- `sara@customer.com` / `password123`
- `omar@customer.com` / `password123`

**Additional Employees:**
- `fatima@employee.com` / `password123`
- `youssef@employee.com` / `password123`

---

**Happy Testing! 🚗✨**
