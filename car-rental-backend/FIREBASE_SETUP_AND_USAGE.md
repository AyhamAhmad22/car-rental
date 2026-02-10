# 🔥 Firebase Storage Setup and Usage Guide

## 📋 Current Situation

You have cars in your database with `image_url = NULL`:
```
1  Toyota  Camry   (image_url: NULL)
2  Honda   CR-V    (image_url: NULL)
3  BMW     X5      (image_url: NULL)
4  Kia     Picanto (image_url: NULL)
```

**You need to upload images to Firebase Storage and save the URLs in the database.**

---

## 🎯 How It Works

### Workflow:
```
1. Manager uploads image via API
   ↓
2. Image stored in Firebase Storage (cloud)
   ↓
3. Firebase returns public URL
   ↓
4. URL saved in database (image_url column)
   ↓
5. Frontend displays image using the URL
```

**You DON'T need to:**
- ❌ Download images and put in code
- ❌ Store images in your project folder
- ❌ Commit images to Git

**You DO need to:**
- ✅ Upload images to Firebase Storage (cloud)
- ✅ Save the Firebase URL in database
- ✅ Frontend displays image from Firebase URL

---

## 🚀 Step-by-Step Setup

### Step 1: Get Firebase Service Account

1. **Go to Firebase Console:**
   - https://console.firebase.google.com/
   - Select your project (or create new one)

2. **Get Service Account JSON:**
   - Click ⚙️ (Settings) → Project Settings
   - Go to "Service Accounts" tab
   - Click "Generate New Private Key"
   - Download the JSON file

3. **Save the JSON file:**
   ```
   car-rental-backend/
   └── src/main/resources/
       └── firebase-service-account.json  ← Place here
   ```

### Step 2: Configure Firebase Storage

1. **Enable Firebase Storage:**
   - In Firebase Console → Storage
   - Click "Get Started"
   - Choose "Start in test mode" (for development)
   - Select location (e.g., us-central1)

2. **Get Storage Bucket Name:**
   - In Firebase Console → Storage
   - Look at the URL or bucket name
   - Format: `your-project-id.appspot.com`

3. **Update application.properties:**
   ```properties
   # Enable Firebase
   firebase.enabled=true
   
   # Path to service account (relative to resources folder)
   firebase.service-account.path=firebase-service-account.json
   
   # Your Firebase Storage bucket name
   firebase.storage.bucket=your-project-id.appspot.com
   ```

### Step 3: Configure Storage Rules (Important!)

In Firebase Console → Storage → Rules:

**For Development (Public Read):**
```json
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /cars/{allPaths=**} {
      allow read: if true;
      allow write: if false;  // Only backend can write
    }
  }
}
```

**For Production (More Secure):**
```json
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /cars/{allPaths=**} {
      allow read: if true;
      allow write: if false;  // Backend handles writes via Admin SDK
    }
  }
}
```

### Step 4: Restart Backend

After placing the JSON file and updating properties:
```bash
# Restart your Spring Boot application
```

**Check logs for:**
```
✅ Firebase initialized successfully
```

If you see this, Firebase is ready!

---

## 📤 How to Upload Images

### Option 1: Using Postman (Recommended for Testing)

1. **Login as Manager:**
   ```http
   POST http://localhost:8080/api/auth/login
   Content-Type: application/json
   
   {
     "email": "ali@manager.com",
     "password": "password123"
   }
   ```
   Copy the `token` from response.

2. **Upload Image:**
   ```http
   POST http://localhost:8080/api/cars/1/image
   Authorization: Bearer {your_token}
   Content-Type: multipart/form-data
   
   file: [Select image file]
   ```

3. **Response:**
   ```json
   {
     "id": 1,
     "brand": "Toyota",
     "model": "Camry",
     "imageUrl": "https://firebasestorage.googleapis.com/v0/b/your-project.appspot.com/o/cars%2F550e8400-e29b-41d4-a716-446655440000.jpg?alt=media",
     ...
   }
   ```

4. **Verify in Database:**
   ```sql
   SELECT id, brand, model, image_url FROM cars WHERE id = 1;
   ```
   Should show the Firebase URL in `image_url` column.

### Option 2: Using Frontend (Flutter)

Your Flutter app can upload images:

```dart
// Example Flutter code
Future<void> uploadCarImage(int carId, File imageFile) async {
  var request = http.MultipartRequest(
    'POST',
    Uri.parse('http://localhost:8080/api/cars/$carId/image'),
  );
  
  request.headers['Authorization'] = 'Bearer $token';
  request.files.add(
    await http.MultipartFile.fromPath('file', imageFile.path),
  );
  
  var response = await request.send();
  // Handle response
}
```

---

## 🖼️ Where to Get Car Images

### Option 1: Download from Internet

1. **Find car images:**
   - Google Images
   - Unsplash (free stock photos)
   - Car manufacturer websites

2. **Save locally:**
   - Save to your computer (e.g., Desktop)
   - Use in Postman upload

3. **Upload via API:**
   - Use Postman to upload each image
   - Image goes to Firebase Storage
   - URL saved in database

### Option 2: Use Placeholder Images

For testing, you can use placeholder services:
- https://via.placeholder.com/800x600?text=Toyota+Camry
- https://picsum.photos/800/600

But these are temporary - better to upload real images to Firebase.

---

## 📝 Complete Example: Upload Image for Car ID 1

### Step 1: Prepare Image
- Find or download a Toyota Camry image
- Save as `camry.jpg` on your computer

### Step 2: Login
```http
POST http://localhost:8080/api/auth/login
{
  "email": "ali@manager.com",
  "password": "password123"
}
```
**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": { ... }
}
```

### Step 3: Upload Image
```http
POST http://localhost:8080/api/cars/1/image
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: multipart/form-data

file: [Select camry.jpg]
```

### Step 4: Verify
```sql
SELECT id, brand, model, image_url FROM cars WHERE id = 1;
```

**Result:**
```
id: 1
brand: Toyota
model: Camry
image_url: https://firebasestorage.googleapis.com/v0/b/.../cars/xxx.jpg?alt=media
```

### Step 5: Test Image URL
- Copy the `image_url` from database
- Paste in browser
- Image should display!

---

## 🔄 Upload Images for All Cars

### Manual Process (One by One):

1. **Car 1 (Toyota Camry):**
   - Find Camry image
   - Upload via Postman: `POST /api/cars/1/image`

2. **Car 2 (Honda CR-V):**
   - Find CR-V image
   - Upload via Postman: `POST /api/cars/2/image`

3. **Car 3 (BMW X5):**
   - Find X5 image
   - Upload via Postman: `POST /api/cars/3/image`

4. **Car 4 (Kia Picanto):**
   - Find Picanto image
   - Upload via Postman: `POST /api/cars/4/image`

### Automated Script (Optional):

You could create a script to upload multiple images, but manual is fine for now.

---

## ✅ Verification Checklist

After setup:

- [ ] Firebase service account JSON in `src/main/resources/`
- [ ] `application.properties` configured
- [ ] Backend starts with "✅ Firebase initialized successfully"
- [ ] Can login as manager
- [ ] Can upload image via Postman
- [ ] Image URL appears in database
- [ ] Image URL works in browser
- [ ] Frontend can display image

---

## 🎯 Quick Summary

**What to do:**

1. **Setup Firebase:**
   - Get service account JSON
   - Place in `src/main/resources/`
   - Update `application.properties`
   - Enable Storage in Firebase Console

2. **Upload Images:**
   - Login as manager
   - Use Postman to upload images
   - Each upload saves URL to database

3. **Display Images:**
   - Frontend reads `image_url` from API
   - Displays image using Firebase URL

**You DON'T store images in code - they're in Firebase Storage (cloud)!**

---

## 🆘 Troubleshooting

### Error: "Firebase Storage is not configured"

**Solution:**
- Check `firebase.enabled=true` in properties
- Verify service account JSON exists
- Check bucket name is correct
- Restart backend

### Error: "Access denied" when uploading

**Solution:**
- Make sure you're logged in as MANAGER
- Check JWT token is valid
- Verify user role is `manager` in database

### Image URL doesn't work in browser

**Solution:**
- Check Firebase Storage rules allow public read
- Verify URL format is correct
- Check image actually uploaded to Firebase Storage

---

## 📚 Next Steps

1. ✅ Setup Firebase (Steps 1-3 above)
2. ✅ Test upload one image (Car ID 1)
3. ✅ Verify URL in database
4. ✅ Upload images for all cars
5. ✅ Test in frontend

---

**Your images will be stored in Firebase Storage (cloud), not in your code! 🚀**
