# MySQL Workbench Setup Guide

This guide will help you configure MySQL Workbench with your Car Rental project.

## Step 1: Connect to MySQL Server in Workbench

1. **Open MySQL Workbench**
2. **Create a new connection** (if you don't have one):
   - Click the "+" button next to "MySQL Connections"
   - Connection Name: `Local MySQL` (or any name you prefer)
   - Hostname: `127.0.0.1` or `localhost`
   - Port: `3306` (default MySQL port)
   - Username: Your MySQL username (usually `root`)
   - Password: Your MySQL password
   - Click "Test Connection" to verify
   - Click "OK" to save

3. **Double-click your connection** to connect

## Step 2: Create the Database

### Option A: Using the SQL Script (Recommended)

1. In MySQL Workbench, go to **File → Open SQL Script**
2. Navigate to: `car-rental-backend/database_setup.sql`
3. Click **Open**
4. Click the **Execute** button (⚡ lightning bolt icon) or press `Ctrl+Shift+Enter`
5. Wait for "Script executed successfully" message

### Option B: Manual Creation

1. In MySQL Workbench, open a new SQL tab
2. Copy and paste the entire content from `database_setup.sql`
3. Click **Execute** or press `Ctrl+Shift+Enter`

## Step 3: Verify Database Creation

1. In the left sidebar, click the **refresh** icon (🔄) next to "SCHEMAS"
2. You should see `car_rental_db` in the list
3. Expand it to see all tables:
   - users
   - employees
   - cars
   - locations
   - bookings
   - wallets
   - wallet_transactions
   - payments
   - notifications

## Step 4: Find Your MySQL Credentials

To configure the Spring Boot application, you need to know:
- **Username**: Usually `root` (check in Workbench connection settings)
- **Password**: The password you use to connect to MySQL Workbench
- **Port**: Usually `3306` (default)

### How to find your credentials:
1. In MySQL Workbench, go to **Edit → Preferences → SQL Editor**
2. Or check your saved connection settings

## Step 5: Update Spring Boot Configuration

1. Open: `car-rental-backend/src/main/resources/application.properties`

2. Update these lines with YOUR MySQL credentials:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/car_rental_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**Example:**
```properties
spring.datasource.username=root
spring.datasource.password=mypassword123
```

## Step 6: Test the Connection

1. **Start the Spring Boot backend:**
   ```bash
   cd car-rental-backend
   mvn spring-boot:run
   ```

2. **Check the console output:**
   - You should see: "Hibernate: create table..." or "Hibernate: alter table..."
   - No connection errors should appear
   - If you see "Connected to MySQL", you're good!

3. **Verify in MySQL Workbench:**
   - Refresh the `car_rental_db` schema
   - Tables should be created/updated
   - You can query tables: Right-click table → "Select Rows - Limit 1000"

## Common Issues & Solutions

### Issue 1: "Access denied for user"
**Solution:** 
- Check username and password in `application.properties`
- Make sure the user has privileges to create databases

### Issue 2: "Unknown database 'car_rental_db'"
**Solution:**
- Run the `database_setup.sql` script first
- Or manually create: `CREATE DATABASE car_rental_db;`

### Issue 3: "Connection refused"
**Solution:**
- Make sure MySQL server is running
- Check if port 3306 is correct
- Verify MySQL service is started (Windows: Services, Mac/Linux: `sudo service mysql start`)

### Issue 4: "Public Key Retrieval is not allowed"
**Solution:**
- The connection string already includes `allowPublicKeyRetrieval=true`
- If still having issues, add `?allowPublicKeyRetrieval=true` to the URL

## Testing Your Setup

### Test 1: Insert Sample Data
Run this in MySQL Workbench:

```sql
USE car_rental_db;

-- Check if tables exist
SHOW TABLES;

-- Insert a test user (password is 'password123' hashed)
INSERT INTO users (name, email, password_hash, role) 
VALUES ('Test User', 'test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'customer');

-- Check the user was inserted
SELECT * FROM users;
```

### Test 2: Verify Spring Boot Connection
1. Start Spring Boot
2. Check console for: "Hibernate: select..." (means it's querying the database)
3. No errors = Success!

## Next Steps

Once your database is configured:
1. ✅ Database created in MySQL Workbench
2. ✅ Spring Boot `application.properties` updated with your credentials
3. ✅ Spring Boot can connect successfully
4. ✅ Start the Flutter app and test the full application

## Quick Reference

**MySQL Workbench Connection:**
- Host: `localhost` or `127.0.0.1`
- Port: `3306`
- Database: `car_rental_db`

**Spring Boot Configuration File:**
- Location: `car-rental-backend/src/main/resources/application.properties`
- Key properties: `spring.datasource.username` and `spring.datasource.password`
