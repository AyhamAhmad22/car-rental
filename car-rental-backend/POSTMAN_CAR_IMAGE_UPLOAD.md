# 📮 Postman - Car Image Upload Request Guide

## 🎯 Overview

This guide shows you how to test the car image upload endpoint using Postman.

---

## 📋 Prerequisites

1. **Backend Running:** `http://localhost:8080`
2. **Manager Account:** Login credentials for a manager user
3. **Test Image:** A JPG or PNG image file (max 5MB)
4. **Car ID:** ID of an existing car in the database

---

## 🔐 Step 1: Login as Manager

### Request

**Method:** `POST`  
**URL:** `http://localhost:8080/api/auth/login`  
**Headers:**
```
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

### Response

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Ali Manager",
    "email": "ali@manager.com",
    "role": "manager"
  }
}
```

**Copy the `token` value!** You'll need it for the next step.

---

## 📤 Step 2: Upload Car Image

### Request Setup

**Method:** `POST`  
**URL:** `http://localhost:8080/api/cars/{carId}/image`

**Replace `{carId}` with actual car ID, e.g.:**
```
http://localhost:8080/api/cars/1/image
```

### Headers

```
Authorization: Bearer {your_token_from_step_1}
```

**Example:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Body Configuration

1. **Select:** `form-data` (NOT raw or x-www-form-urlencoded)
2. **Add Key:** `file`
3. **Change Type:** Click dropdown next to key name → Select `File` (not Text)
4. **Select File:** Click "Select Files" → Choose your image file

**Important:**
- Key name must be exactly: `file`
- Type must be: `File` (not Text)
- File must be an image (jpg, png, jpeg, etc.)
- File size must be ≤ 5MB

### Visual Guide

```
┌─────────────────────────────────────┐
│ POST http://localhost:8080/api/...  │
├─────────────────────────────────────┤
│ Headers                              │
│ ┌─────────────────────────────────┐ │
│ │ Authorization: Bearer {token}   │ │
│ └─────────────────────────────────┘ │
├─────────────────────────────────────┤
│ Body                                 │
│ ○ none  ○ form-data  ○ x-www-form... │
│                                      │
│ Key          │ Value    │ Type      │
│ ─────────────┼──────────┼────────── │
│ file         │ [Select] │ File ▼    │
│              │ Files    │           │
└─────────────────────────────────────┘
```

---

## ✅ Expected Response (200 OK)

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

**Key Points:**
- ✅ Status: `200 OK`
- ✅ Response includes updated car object
- ✅ `imageUrl` field contains Firebase Storage URL
- ✅ URL is publicly accessible

---

## ❌ Error Responses

### 401 Unauthorized

**Cause:** Missing or invalid JWT token

**Response:**
```json
{
  "error": "Authentication required"
}
```

**Solution:**
- Login again to get fresh token
- Check token is in `Authorization: Bearer {token}` format
- Verify token hasn't expired

---

### 403 Forbidden

**Cause:** User is not a MANAGER (Customer or Employee trying to upload)

**Response:**
```json
{
  "error": "Access denied. Only managers can upload car images."
}
```

**Solution:**
- Login as manager account
- Use manager JWT token
- Verify user role is `manager` in database

---

### 400 Bad Request - Invalid File Type

**Cause:** File is not an image

**Response:**
```json
{
  "error": "File must be an image (jpg, png, etc.)"
}
```

**Solution:**
- Use image file (jpg, png, jpeg, gif, webp)
- Check file extension
- Verify file is actually an image

---

### 400 Bad Request - Empty File

**Cause:** No file selected or file is empty

**Response:**
```json
{
  "error": "File is required"
}
```

**Solution:**
- Select a file in Postman
- Ensure file has content
- Check file size > 0

---

### 404 Not Found

**Cause:** Car ID doesn't exist

**Response:**
```json
{
  "error": "Car not found"
}
```

**Solution:**
- Verify car ID exists in database
- Check URL: `/api/cars/{correctId}/image`
- List cars first: `GET /api/cars`

---

### 503 Service Unavailable

**Cause:** Firebase Storage not configured

**Response:**
```json
{
  "error": "Image upload is not available. Firebase Storage is not configured."
}
```

**Solution:**
- Set `firebase.enabled=true` in `application.properties`
- Add Firebase service account JSON file
- Configure Firebase Storage bucket name
- Restart backend

---

## 🧪 Testing Different Scenarios

### Test 1: Manager Upload (Should Work)

1. Login as manager
2. Upload image to car
3. **Expected:** 200 OK with `imageUrl` in response

### Test 2: Customer Upload (Should Fail)

1. Login as customer
2. Try to upload image
3. **Expected:** 403 Forbidden

### Test 3: Employee Upload (Should Fail)

1. Login as employee
2. Try to upload image
3. **Expected:** 403 Forbidden

### Test 4: Invalid File Type (Should Fail)

1. Login as manager
2. Upload a text file (not image)
3. **Expected:** 400 Bad Request

### Test 5: No Authentication (Should Fail)

1. Don't include Authorization header
2. Try to upload image
3. **Expected:** 401 Unauthorized

---

## 📝 Postman Collection JSON

Save this as a Postman collection:

```json
{
  "info": {
    "name": "Car Image Upload",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "1. Login as Manager",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"ali@manager.com\",\n  \"password\": \"password123\"\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/auth/login",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "auth", "login"]
        }
      }
    },
    {
      "name": "2. Upload Car Image",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{manager_token}}",
            "type": "text"
          }
        ],
        "body": {
          "mode": "formdata",
          "formdata": [
            {
              "key": "file",
              "type": "file",
              "src": []
            }
          ]
        },
        "url": {
          "raw": "http://localhost:8080/api/cars/1/image",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "cars", "1", "image"]
        }
      }
    }
  ],
  "variable": [
    {
      "key": "manager_token",
      "value": "",
      "type": "string"
    }
  ]
}
```

**Usage:**
1. Import this JSON into Postman
2. Run "1. Login as Manager"
3. Copy token from response
4. Set `manager_token` variable
5. Run "2. Upload Car Image"

---

## ✅ Verification Steps

After successful upload:

1. **Check Response:**
   - Status: 200 OK
   - `imageUrl` field present
   - URL is valid Firebase Storage URL

2. **Check Database:**
   ```sql
   SELECT id, brand, model, image_url 
   FROM cars 
   WHERE id = 1;
   ```
   - `image_url` should contain the Firebase URL

3. **Check Firebase Storage:**
   - Go to Firebase Console
   - Navigate to Storage
   - Check `cars/` folder
   - Image should be there

4. **Test Image URL:**
   - Copy `imageUrl` from response
   - Paste in browser
   - Image should display

---

## 🎯 Quick Reference

| Step | Action | Expected Result |
|------|--------|----------------|
| 1 | Login as manager | Get JWT token |
| 2 | POST `/api/cars/1/image` | 200 OK with `imageUrl` |
| 3 | Verify database | `image_url` updated |
| 4 | Test image URL | Image displays in browser |

---

**You're all set to test car image uploads! 🚀**
