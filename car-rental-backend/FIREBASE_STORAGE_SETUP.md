# 🔥 Firebase Storage Integration Guide

## Overview

This guide explains how to set up Firebase Storage for car image uploads in your Car Rental application.

---

## 📋 Prerequisites

1. **Firebase Project** - Create one at [Firebase Console](https://console.firebase.google.com/)
2. **Service Account Key** - Download JSON file from Firebase Console
3. **Storage Bucket** - Enable Firebase Storage in your Firebase project

---

## 🚀 Setup Steps

### Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select existing project
3. Note your **Project ID** (e.g., `car-rental-app-12345`)

### Step 2: Enable Firebase Storage

1. In Firebase Console, go to **Storage** section
2. Click **Get Started**
3. Choose **Start in production mode** (or test mode for development)
4. Select a location for your storage bucket
5. Your bucket name will be: `{project-id}.appspot.com`

### Step 3: Generate Service Account Key

1. In Firebase Console, go to **Project Settings** (gear icon)
2. Go to **Service Accounts** tab
3. Click **Generate New Private Key**
4. Download the JSON file
5. **Rename it to:** `firebase-service-account.json`

### Step 4: Add Service Account File to Project

**Option A: Classpath (Recommended for JAR deployment)**
- Place `firebase-service-account.json` in `src/main/resources/`
- File will be included in JAR

**Option B: File System (For development)**
- Place file anywhere on your system
- Update `application.properties` with absolute path:
  ```properties
  firebase.service-account.path=/path/to/firebase-service-account.json
  ```

### Step 5: Configure application.properties

Update `src/main/resources/application.properties`:

```properties
# Firebase Configuration
firebase.service-account.path=firebase-service-account.json
firebase.storage.bucket=your-project-id.appspot.com
```

**Replace:**
- `your-project-id.appspot.com` with your actual Firebase Storage bucket name

**Example:**
```properties
firebase.storage.bucket=car-rental-app-12345.appspot.com
```

### Step 6: Update Database Schema

The `image_url` column already exists in the `cars` table. If you need to add it manually:

```sql
ALTER TABLE cars 
ADD COLUMN image_url TEXT NULL;
```

---

## 🔐 Security Rules (Firebase Console)

Set up Firebase Storage security rules:

1. Go to **Storage** → **Rules** tab
2. Update rules to allow public read, authenticated write:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Public read access for car images
    match /cars/{imageId} {
      allow read: if true;
      allow write: if request.auth != null; // Only authenticated users
    }
  }
}
```

**For production**, restrict write access to admin only:
```javascript
match /cars/{imageId} {
  allow read: if true;
  allow write: if request.auth.token.admin == true;
}
```

---

## 📡 API Endpoints

### Upload Car Image (MANAGER ONLY)

**Endpoint:** `POST /api/cars/{id}/image`

**Headers:**
```
Authorization: Bearer {JWT_TOKEN}
Content-Type: multipart/form-data
```

**Request:**
- `file`: Image file (multipart/form-data)
- Max file size: 5MB
- Supported formats: jpg, png, gif, webp, etc.

**Response (200):**
```json
{
  "id": 1,
  "brand": "Toyota",
  "model": "Camry",
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/...",
  ...
}
```

**Error Responses:**
- `401 Unauthorized` - Missing/invalid token
- `403 Forbidden` - Not a manager
- `400 Bad Request` - Invalid file or car not found
- `500 Internal Server Error` - Upload failed

**Example (cURL):**
```bash
curl -X POST http://localhost:8080/api/cars/1/image \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@/path/to/car-image.jpg"
```

**Example (Postman):**
1. Method: `POST`
2. URL: `http://localhost:8080/api/cars/1/image`
3. Headers:
   - `Authorization: Bearer {your-manager-token}`
4. Body → form-data:
   - Key: `file` (type: File)
   - Value: Select image file

---

## 🎨 Frontend Integration (Flutter)

### 1. Add Dependencies

Add to `pubspec.yaml`:
```yaml
dependencies:
  http: ^1.1.0
  image_picker: ^1.0.4
  cached_network_image: ^3.3.0
```

### 2. Upload Image Function

```dart
import 'dart:io';
import 'package:http/http.dart' as http;
import 'package:image_picker/image_picker.dart';

Future<String?> uploadCarImage(int carId, File imageFile, String token) async {
  try {
    var request = http.MultipartRequest(
      'POST',
      Uri.parse('http://localhost:8080/api/cars/$carId/image'),
    );

    // Add authorization header
    request.headers['Authorization'] = 'Bearer $token';

    // Add image file
    request.files.add(
      await http.MultipartFile.fromPath('file', imageFile.path),
    );

    // Send request
    var response = await request.send();
    var responseBody = await response.stream.bytesToString();

    if (response.statusCode == 200) {
      // Parse response to get imageUrl
      var jsonResponse = json.decode(responseBody);
      return jsonResponse['imageUrl'];
    } else {
      print('Upload failed: ${response.statusCode}');
      return null;
    }
  } catch (e) {
    print('Error uploading image: $e');
    return null;
  }
}
```

### 3. Display Car Image

```dart
import 'package:cached_network_image/cached_network_image.dart';

Widget buildCarImage(String? imageUrl) {
  if (imageUrl == null || imageUrl.isEmpty) {
    return Image.asset('assets/placeholder_car.png');
  }
  
  return CachedNetworkImage(
    imageUrl: imageUrl,
    placeholder: (context, url) => CircularProgressIndicator(),
    errorWidget: (context, url, error) => Icon(Icons.error),
    fit: BoxFit.cover,
  );
}
```

### 4. Upload Button (MANAGER Only)

```dart
import 'package:image_picker/image_picker.dart';

Future<void> pickAndUploadImage() async {
  final picker = ImagePicker();
  final pickedFile = await picker.pickImage(source: ImageSource.gallery);
  
  if (pickedFile != null) {
    File imageFile = File(pickedFile.path);
    String? imageUrl = await uploadCarImage(carId, imageFile, userToken);
    
    if (imageUrl != null) {
      // Update car in your state
      setState(() {
        car.imageUrl = imageUrl;
      });
    }
  }
}

// Show upload button only for MANAGER
if (userRole == 'manager') {
  ElevatedButton(
    onPressed: pickAndUploadImage,
    child: Text('Upload Image'),
  ),
}
```

---

## ✅ Testing

### Test Upload (Postman)

1. **Login as Manager:**
   ```
   POST http://localhost:8080/api/auth/login
   Body: {
     "email": "ali@manager.com",
     "password": "password123"
   }
   ```

2. **Copy JWT token from response**

3. **Upload Image:**
   ```
   POST http://localhost:8080/api/cars/1/image
   Headers:
     Authorization: Bearer {token}
   Body (form-data):
     file: [select image file]
   ```

4. **Verify:**
   - Check response contains `imageUrl`
   - GET `/api/cars/1` should return car with `imageUrl`

### Test View (Any Role)

```
GET http://localhost:8080/api/cars
```

Response should include `imageUrl` for each car.

---

## 🐛 Troubleshooting

### Error: "Firebase not initialized"

**Solution:**
- Check `firebase-service-account.json` exists in `src/main/resources/`
- Verify file path in `application.properties`
- Check file permissions

### Error: "Storage bucket not found"

**Solution:**
- Verify bucket name in `application.properties`
- Format: `{project-id}.appspot.com`
- Check Firebase Console → Storage → bucket name

### Error: "Permission denied"

**Solution:**
- Check Firebase Storage security rules
- Verify service account has Storage Admin role
- Check JWT token is valid and user is MANAGER

### Error: "File size exceeds limit"

**Solution:**
- Max file size is 5MB
- Compress image before upload
- Or increase limit in `FirebaseStorageService.java`

### Images not displaying

**Solution:**
- Check `imageUrl` is not null in database
- Verify Firebase Storage security rules allow public read
- Test URL directly in browser
- Check CORS settings

---

## 📝 File Structure

```
car-rental-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/carrental/
│   │   │       ├── config/
│   │   │       │   └── FirebaseConfig.java
│   │   │       ├── service/
│   │   │       │   └── FirebaseStorageService.java
│   │   │       └── controller/
│   │   │           └── CarController.java (updated)
│   │   └── resources/
│   │       ├── application.properties (updated)
│   │       └── firebase-service-account.json ⚠️ ADD THIS FILE
│   └── test/
└── pom.xml (updated)
```

---

## 🔒 Security Notes

1. **Service Account Key** - Keep it secret! Never commit to public repos
2. **Storage Rules** - Restrict write access in production
3. **File Validation** - Backend validates file type and size
4. **Role-Based Access** - Only MANAGER can upload images
5. **JWT Authentication** - All uploads require valid token

---

## 📚 Additional Resources

- [Firebase Storage Documentation](https://firebase.google.com/docs/storage)
- [Firebase Admin SDK Java](https://firebase.google.com/docs/admin/setup)
- [Spring Boot File Upload](https://spring.io/guides/gs/uploading-files/)

---

## ✅ Checklist

- [ ] Firebase project created
- [ ] Storage enabled
- [ ] Service account key downloaded
- [ ] `firebase-service-account.json` added to `src/main/resources/`
- [ ] `application.properties` updated with bucket name
- [ ] Dependencies added to `pom.xml`
- [ ] Backend compiled successfully
- [ ] Upload endpoint tested with Postman
- [ ] Images displaying in frontend
- [ ] Security rules configured

---

**Happy Coding! 🚗✨**
