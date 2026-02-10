# 🔧 MySQL Migration Fix - image_url Column

## ❌ Problem

MySQL doesn't support `IF NOT EXISTS` in `ALTER TABLE ADD COLUMN` statements. This causes the error:

```
Error Code: 1064. You have an error in your SQL syntax...
```

## ✅ Solution

I've created **3 different SQL scripts** for you to choose from:

---

## 📁 Available SQL Scripts

### 1. **Simple Script** (Recommended for Quick Setup)
**File:** `src/main/resources/db/migration/add_image_url_simple.sql`

**Usage:**
```sql
USE car_rental_db;

ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';
```

**Pros:**
- ✅ Simple and straightforward
- ✅ Works in all MySQL versions
- ✅ Fast execution

**Cons:**
- ⚠️ Will error if column already exists (but you can ignore the error)

**When to use:** First time setup, or if you're sure column doesn't exist

---

### 2. **Safe Script** (Recommended for Production)
**File:** `src/main/resources/db/migration/add_image_url_safe.sql`

**Usage:**
```sql
-- Checks if column exists first, then adds it
-- Safe to run multiple times
```

**Pros:**
- ✅ Checks if column exists before adding
- ✅ Safe to run multiple times (idempotent)
- ✅ No errors if column already exists

**Cons:**
- ⚠️ Slightly more complex (uses prepared statements)

**When to use:** Production environments, or when you're not sure if column exists

---

### 3. **Original Migration Script**
**File:** `src/main/resources/db/migration/V001__add_image_url_to_cars.sql`

**Usage:**
- This is for Flyway/Liquibase migrations
- Uses the same safe approach as script #2

---

## 🚀 Quick Fix - Run This Now

### Option A: Simple (Fastest)

```sql
USE car_rental_db;

ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';
```

**If you get error "Duplicate column name 'image_url'":**
- ✅ That's okay! It means the column already exists
- ✅ You're done - no action needed

---

### Option B: Safe (Recommended)

Run the safe script:
```sql
SOURCE src/main/resources/db/migration/add_image_url_safe.sql;
```

Or copy-paste the content from `add_image_url_safe.sql`

---

## ✅ Verify Column Was Added

After running the script, verify:

```sql
-- Check if column exists
DESCRIBE cars;

-- Or more detailed:
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'car_rental_db'
  AND TABLE_NAME = 'cars' 
  AND COLUMN_NAME = 'image_url';
```

**Expected Output:**
```
COLUMN_NAME: image_url
DATA_TYPE: text
IS_NULLABLE: YES
COLUMN_COMMENT: Firebase Storage public URL for car image
```

---

## 🔍 Check Current State

Before running migration, check if column already exists:

```sql
SELECT COLUMN_NAME 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'car_rental_db'
  AND TABLE_NAME = 'cars' 
  AND COLUMN_NAME = 'image_url';
```

**If you get a result:** Column already exists - no migration needed!  
**If you get empty result:** Column doesn't exist - run migration

---

## 📝 Step-by-Step Instructions

### Step 1: Connect to MySQL

```bash
mysql -u root -p
```

### Step 2: Select Database

```sql
USE car_rental_db;
```

### Step 3: Run Migration

**Simple approach:**
```sql
ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';
```

**Or safe approach:**
```sql
SOURCE src/main/resources/db/migration/add_image_url_safe.sql;
```

### Step 4: Verify

```sql
DESCRIBE cars;
```

You should see `image_url` in the column list.

---

## ⚠️ Common Errors and Solutions

### Error: "Duplicate column name 'image_url'"

**Meaning:** Column already exists

**Solution:** 
- ✅ No action needed
- ✅ Column is already there
- ✅ You can proceed

---

### Error: "Table 'car_rental_db.cars' doesn't exist"

**Meaning:** Wrong database or table name

**Solution:**
```sql
-- Check current database
SELECT DATABASE();

-- List all databases
SHOW DATABASES;

-- List tables in current database
SHOW TABLES;
```

---

### Error: "Access denied"

**Meaning:** Insufficient permissions

**Solution:**
- Use root user or user with ALTER TABLE permissions
- Or grant permissions:
```sql
GRANT ALTER ON car_rental_db.* TO 'your_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## ✅ Quick Reference

| Script | File | When to Use |
|--------|------|-------------|
| **Simple** | `add_image_url_simple.sql` | First time, quick setup |
| **Safe** | `add_image_url_safe.sql` | Production, unsure if exists |
| **Migration** | `V001__add_image_url_to_cars.sql` | Flyway/Liquibase |

---

## 🎯 Recommended Action

**For your current situation, run:**

```sql
USE car_rental_db;

ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';
```

**If you get "Duplicate column" error:** ✅ You're done!  
**If it succeeds:** ✅ Column added successfully!

Then verify:
```sql
DESCRIBE cars;
```

---

**Your migration is now fixed and ready to use! 🚀**
