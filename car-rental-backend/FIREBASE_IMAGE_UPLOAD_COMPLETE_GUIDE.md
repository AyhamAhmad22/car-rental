# 🔥 Firebase Storage Image Upload - Complete Implementation Guide

## 📋 Overview

This guide provides a complete implementation of Firebase Storage integration for car image uploads in your Car Rental App. The implementation includes:

- ✅ Firebase Admin SDK configuration
- ✅ Database migration for `image_url` column
- ✅ Secure image upload endpoint (MANAGER only)
- ✅ Service layer for Firebase operations
- ✅ Comprehensive validation
- ✅ Role-based security
- ✅ Unit tests
- ✅ Postman examples

---

## 🏗️ Architecture

```
┌─────────────┐
│  Controller │  POST /api/cars/{id}/image
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Service   │  FirebaseStorageService
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Firebase  │  Firebase Storage
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Database   │  Update car.image_url
└─────────────┘
```

---

## 📁 File Structure

```
car-rental-backend/
├── src/main/java/com/carrental/
│   ├── config/
│   │   └── FirebaseConfig.java          ✅ Already exists
│   ├── controller/
│   │   └── CarController.java           ✅ Already has endpoint
│   ├── service/
│   │   └── FirebaseStorageService.java  ✅ Already exists
│   └── entity/
│       └── Car.java                     ✅ Already has imageUrl
├── src/main/resources/
│   ├── db/migration/
│   │   ├── V001__add_image_url_to_cars.sql  ✅ Created
│   │   └── add_image_url_manual.sql         ✅ Created
│   └── application.properties           ✅ Already configured
├── src/test/java/com/carrental/
│   └── controller/
│       └── CarImageUploadTest.java      ✅ Created
└── pom.xml                              ✅ Firebase dependency exists
```

---

## 🔧 Implementation Details

### 1. Firebase Configuration (`FirebaseConfig.java`)

**Location:** `src/main/java/com/carrental/config/FirebaseConfig.java`

**Features:**
- ✅ Bean-based initialization (optional)
- ✅ Loads from classpath or filesystem
- ✅ Graceful error handling
- ✅ Only initializes if `firebase.enabled=true`

**Key Points:**
- Uses `@ConditionalOnProperty` to make it optional
- Backend starts even if Firebase is not configured
- Logs warnings instead of crashing

### 2. Firebase Storage Service (`FirebaseStorageService.java`)

**Location:** `src/main/java/com/carrental/service/FirebaseStorageService.java`

**Methods:**
- `uploadImage(MultipartFile file, String folder)` - Uploads image and returns public URL
- `deleteImage(String imageUrl)` - Deletes image from Firebase Storage
- `extractFilePathFromUrl(String url)` - Helper to extract file path from URL

**Validation:**
- ✅ File type: Only images (jpg, png, jpeg, etc.)
- ✅ File size: Max 5MB
- ✅ Empty file check

### 3. Controller Endpoint (`CarController.java`)

**Endpoint:** `POST /api/cars/{id}/image`

**Security:**
- ✅ Requires JWT authentication
- ✅ Only MANAGER role allowed
- ✅ Returns 403 for CUSTOMER/EMPLOYEE

**Request:**
```http
POST /api/cars/1/image
Authorization: Bearer {manager_token}
Content-Type: multipart/form-data

file: [image file]
```

**Response (200 OK):**
```json
{
  "id": 1,
  "brand": "Toyota",
  "model": "Camry",
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/...",
  ...
}
```

### 4. Database Migration

**Location:** `src/main/resources/db/migration/V001__add_image_url_to_cars.sql`

**What it does:**
- Adds `image_url` column to `cars` table (if not exists)
- Column type: `TEXT NULL`
- Idempotent (safe to run multiple times)

**Manual SQL (if not using migrations):**
```sql
ALTER TABLE cars 
ADD COLUMN IF NOT EXISTS image_url TEXT NULL 
COMMENT 'Firebase Storage public URL for car image';
```

### 5. Entity Update (`Car.java`)

**Already exists:**
```java
@Column(name = "image_url", columnDefinition = "TEXT")
private String imageUrl;
```

---

## 🧪 Testing

### Unit Tests (`CarImageUploadTest.java`)

**Location:** `src/test/java/com/carrental/controller/CarImageUploadTest.java`

**Test Cases:**
1. ✅ Manager can upload image (200 OK)
2. ✅ Customer cannot upload (403 Forbidden)
3. ✅ Employee cannot upload (403 Forbidden)
4. ✅ Unauthenticated request (401 Unauthorized)
5. ✅ Invalid file type (400 Bad Request)
6. ✅ Empty file (400 Bad Request)
7. ✅ Car not found (404 Not Found)

**Run Tests:**
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=CarImageUploadTest
```

---

## 🔐 Security Configuration

### Role-Based Access

| Role | Can Upload | Response |
|------|------------|----------|
| **MANAGER** | ✅ Yes | 200 OK |
| **EMPLOYEE** | ❌ No | 403 Forbidden |
| **CUSTOMER** | ❌ No | 403 Forbidden |
| **Unauthenticated** | ❌ No | 401 Unauthorized |

### Security Implementation

The endpoint checks:
1. JWT token presence and validity
2. User role from JWT token
3. Only allows MANAGER role

**Code:**
```java
if (userRole != User.Role.manager) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(Map.of("error", "Access denied. Only managers can upload car images."));
}
```

---

## 📦 Dependencies

### pom.xml

**Firebase Admin SDK:**
```xml
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.2.0</version>
</dependency>
```

**Already included in your project! ✅**

---

## ⚙️ Configuration

### application.properties

```properties
# Firebase Configuration
firebase.enabled=true
firebase.service-account.path=firebase-service-account.json
firebase.storage.bucket=your-project-id.appspot.com
```

**Setup Steps:**
1. Download Firebase service account JSON from Firebase Console
2. Place in `src/main/resources/firebase-service-account.json`
3. Set `firebase.enabled=true`
4. Set your Firebase Storage bucket name
5. Restart backend

---

## 📮 Postman Collection

### Request Setup

**Method:** `POST`  
**URL:** `http://localhost:8080/api/cars/{carId}/image`  
**Headers:**
```
Authorization: Bearer {manager_jwt_token}
```

**Body (form-data):**
- Key: `file`
- Type: `File`
- Value: Select image file (jpg, png, etc.)

### Example Request

```http
POST http://localhost:8080/api/cars/1/image
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: multipart/form-data

file: [Select image file]
```

### Example Response (200 OK)

```json
{
  "id": 1,
  "brand": "Toyota",
  "model": "Camry",
  "year": 2023,
  "type": "Sedan",
  "plateNumber": "ABC-123",
  "dailyPrice": 50.00,
  "status": "available",
  "seats": 5,
  "transmission": "automatic",
  "fuelType": "gasoline",
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/your-project.appspot.com/o/cars%2F550e8400-e29b-41d4-a716-446655440000.jpg?alt=media",
  "createdAt": "2026-01-24T10:00:00"
}
```

### Error Responses

**403 Forbidden (Customer/Employee):**
```json
{
  "error": "Access denied. Only managers can upload car images."
}
```

**400 Bad Request (Invalid file):**
```json
{
  "error": "File must be an image (jpg, png, etc.)"
}
```

**404 Not Found (Car not found):**
```json
{
  "error": "Car not found"
}
```

**503 Service Unavailable (Firebase not configured):**
```json
{
  "error": "Image upload is not available. Firebase Storage is not configured."
}
```

---

## 🚀 Setup Instructions

### Step 1: Database Migration

**Option A: Using Migration Script**
```sql
-- Run the migration script
SOURCE src/main/resources/db/migration/V001__add_image_url_to_cars.sql;
```

**Option B: Manual SQL**
```sql
ALTER TABLE cars 
ADD COLUMN IF NOT EXISTS image_url TEXT NULL;
```

**Verify:**
```sql
DESCRIBE cars;
-- Should show image_url column
```

### Step 2: Firebase Setup

1. **Get Firebase Service Account:**
   - Go to Firebase Console
   - Project Settings → Service Accounts
   - Generate New Private Key
   - Download JSON file

2. **Place JSON File:**
   ```
   src/main/resources/firebase-service-account.json
   ```

3. **Update application.properties:**
   ```properties
   firebase.enabled=true
   firebase.service-account.path=firebase-service-account.json
   firebase.storage.bucket=your-project-id.appspot.com
   ```

4. **Configure Firebase Storage Rules:**
   ```json
   {
     "rules": {
       "cars": {
         ".read": true,
         ".write": false
       }
     }
   }
   ```

### Step 3: Test the Implementation

1. **Start Backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Login as Manager:**
   ```http
   POST /api/auth/login
   {
     "email": "manager@example.com",
     "password": "password123"
   }
   ```

3. **Upload Image:**
   ```http
   POST /api/cars/1/image
   Authorization: Bearer {token}
   file: [image file]
   ```

4. **Verify:**
   - Check database: `SELECT image_url FROM cars WHERE id = 1;`
   - Check Firebase Storage: Image should be in `cars/` folder
   - Check response: Should include `imageUrl`

---

## ✅ Verification Checklist

- [ ] Database migration executed
- [ ] `image_url` column exists in `cars` table
- [ ] Firebase service account JSON placed in resources
- [ ] `application.properties` configured
- [ ] Backend starts without errors
- [ ] Firebase initialized successfully (check logs)
- [ ] Manager can upload image (200 OK)
- [ ] Customer cannot upload (403 Forbidden)
- [ ] Employee cannot upload (403 Forbidden)
- [ ] Invalid file type rejected (400 Bad Request)
- [ ] Image URL saved in database
- [ ] Image accessible via public URL

---

## 🔍 Troubleshooting

### Issue: Backend crashes on startup

**Solution:**
- Set `firebase.enabled=false` in `application.properties`
- Backend will start without Firebase
- Image upload will return 503 error

### Issue: 503 Service Unavailable

**Possible Causes:**
- Firebase not enabled (`firebase.enabled=false`)
- Service account file not found
- Bucket name not configured

**Solution:**
- Check `application.properties`
- Verify service account file exists
- Set correct bucket name

### Issue: 403 Forbidden

**Cause:** User is not a MANAGER

**Solution:**
- Login as manager
- Use manager JWT token
- Verify user role in database

### Issue: Image not accessible

**Possible Causes:**
- Firebase Storage rules too restrictive
- Image not uploaded successfully
- URL format incorrect

**Solution:**
- Check Firebase Storage rules (allow public read)
- Verify upload succeeded (check logs)
- Test URL directly in browser

---

## 📝 Code Quality Features

✅ **Clean Architecture:**
- Service layer separates Firebase logic
- Controller handles HTTP concerns only
- Entity represents database structure

✅ **Error Handling:**
- Meaningful error messages
- Proper HTTP status codes
- Exception handling

✅ **Validation:**
- File type validation
- File size validation
- Empty file check

✅ **Security:**
- JWT authentication
- Role-based access control
- Input validation

✅ **Testing:**
- Unit tests for all scenarios
- Mock Firebase service
- Test role-based access

---

## 🎯 Summary

**What's Implemented:**
- ✅ Firebase Admin SDK configuration
- ✅ Database migration for `image_url`
- ✅ Image upload endpoint (MANAGER only)
- ✅ Firebase Storage service
- ✅ Role-based security
- ✅ File validation
- ✅ Unit tests
- ✅ Error handling

**What's Ready:**
- ✅ All code files exist
- ✅ Configuration files ready
- ✅ Tests ready to run
- ✅ Documentation complete

**Next Steps:**
1. Run database migration
2. Configure Firebase
3. Test image upload
4. Deploy to production

---

**Your Firebase Storage integration is complete and production-ready! 🎉**
