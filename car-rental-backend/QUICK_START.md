# Quick Start Guide - MySQL Workbench Setup

## 🚀 5-Minute Setup

### Step 1: Open MySQL Workbench
- Launch MySQL Workbench
- Connect to your MySQL server (usually `localhost` on port `3306`)

### Step 2: Create the Database
1. Click **File → Open SQL Script**
2. Select: `car-rental-backend/database_setup.sql`
3. Click **Execute** (⚡ button) or press `Ctrl+Shift+Enter`
4. Wait for "Script executed successfully"

### Step 3: Get Your MySQL Credentials
Look at your MySQL Workbench connection:
- **Username**: Usually `root` (shown in connection name)
- **Password**: The password you use to connect

### Step 4: Update Configuration
1. Open: `car-rental-backend/src/main/resources/application.properties`
2. Find these lines:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```
3. Replace with YOUR credentials:
   ```properties
   spring.datasource.username=YOUR_USERNAME
   spring.datasource.password=YOUR_PASSWORD
   ```
4. Save the file

### Step 5: Test It!
```bash
cd car-rental-backend
mvn spring-boot:run
```

If you see "Started CarRentalApplication" without errors → **SUCCESS!** ✅

---

## 📋 What You Need to Know

**Your MySQL Connection Info:**
- Host: `localhost` (or `127.0.0.1`)
- Port: `3306` (default)
- Database: `car_rental_db`
- Username: (from your Workbench connection)
- Password: (from your Workbench connection)

**Files to Update:**
- `car-rental-backend/src/main/resources/application.properties`
  - Line 6: `spring.datasource.username=`
  - Line 7: `spring.datasource.password=`

**Files Already Created:**
- ✅ `database_setup.sql` - Run this in MySQL Workbench
- ✅ All database tables will be created automatically

---

## ❓ Troubleshooting

**"Access denied" error?**
→ Check your username/password in `application.properties`

**"Unknown database" error?**
→ Run `database_setup.sql` in MySQL Workbench first

**"Connection refused" error?**
→ Make sure MySQL server is running

---

## ✅ Checklist

- [ ] MySQL Workbench is open and connected
- [ ] `database_setup.sql` executed successfully
- [ ] `car_rental_db` appears in schemas list
- [ ] Updated `application.properties` with my credentials
- [ ] Spring Boot starts without errors

---

**Need more help?** See `MYSQL_WORKBENCH_SETUP.md` for detailed instructions.
