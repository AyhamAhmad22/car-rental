# 🔐 How to Login as Manager

## ✅ **Step 1: Create Manager Account (If Not Already Created)**

Before you can login, you need to create the manager account via Postman:

### **Using Postman:**

1. **Open Postman**
2. **Method:** `POST`
3. **URL:** `http://localhost:8080/api/auth/register`
4. **Headers:**
   ```
   Content-Type: application/json
   ```
5. **Body (JSON):**
   ```json
   {
     "name": "Ali Manager",
     "email": "ali@manager.com",
     "phone": "0599999999",
     "password": "password123",
     "role": "manager"
   }
   ```
6. **Click Send**
7. **Expected Response:** You'll get a token and user data (201 status)

---

## ✅ **Step 2: Login in Flutter App**

### **Login Credentials:**

- **Email:** `ali@manager.com`
- **Password:** `password123`

### **Steps:**

1. **Open your Flutter app**
2. **On the login screen**, enter:
   - Email: `ali@manager.com`
   - Password: `password123`
3. **Click "Login"**
4. **You'll be redirected to the Manager Dashboard** with statistics!

---

## 🔍 **Check if Manager Exists**

If you're not sure if the manager account exists, check in MySQL:

```sql
SELECT id, name, email, role, is_active 
FROM users 
WHERE role = 'manager';
```

**Expected Result:**
- Should show **1 manager** with email `ali@manager.com`
- If it shows 0, create the manager using Step 1 above

---

## ⚠️ **Troubleshooting**

### **Problem: "Invalid credentials" or Login fails**

**Solution 1:** Make sure manager account exists
- Run the Postman request from Step 1
- Check database: `SELECT * FROM users WHERE email = 'ali@manager.com';`

**Solution 2:** Check backend is running
- Backend must be running on `http://localhost:8080`
- Check terminal for: `Tomcat started on port 8080`

**Solution 3:** Verify password
- Make sure you're using: `password123` (lowercase, no spaces)

**Solution 4:** Check email
- Make sure you're using: `ali@manager.com` (exact spelling)

---

## 🎯 **After Login**

Once logged in as manager, you can:

- ✅ View **Manager Dashboard** with real statistics
- ✅ **Manage Cars** (add, edit, delete)
- ✅ **Manage Employees** (view, add, edit)
- ✅ **View Employee Bookings**
- ✅ See **real-time counts** for:
  - Customers
  - Employees
  - Cars
  - Total Bookings
  - Active Bookings
  - Cancelled Bookings

---

## 📝 **Quick Summary**

1. **Create manager** via Postman (if not exists)
2. **Open Flutter app**
3. **Login with:**
   - Email: `ali@manager.com`
   - Password: `password123`
4. **Enjoy the Manager Dashboard!** 🎉

---

## 🔗 **Related Files**

- `POSTMAN_SETUP.md` - Full guide for creating all users
- `STATISTICS_GUIDE.md` - How statistics work
- `HOW_TO_ADD_CARS.md` - How to add cars after login
