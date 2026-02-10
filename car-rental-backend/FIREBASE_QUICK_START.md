# 🔥 Firebase Storage - Quick Start

## ⚡ 5-Minute Setup

### 1. Get Firebase Service Account Key

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project → **Project Settings** → **Service Accounts**
3. Click **Generate New Private Key**
4. Download JSON file
5. Rename to: `firebase-service-account.json`
6. Place in: `src/main/resources/firebase-service-account.json`

### 2. Get Storage Bucket Name

1. Firebase Console → **Storage**
2. Your bucket name: `{project-id}.appspot.com`
3. Copy it

### 3. Update application.properties

```properties
firebase.service-account.path=firebase-service-account.json
firebase.storage.bucket=YOUR-PROJECT-ID.appspot.com
```

**Replace `YOUR-PROJECT-ID` with your actual project ID**

### 4. Rebuild Project

```bash
mvn clean install
```

### 5. Test Upload (Postman)

**Login as Manager:**
```
POST http://localhost:8080/api/auth/login
{
  "email": "ali@manager.com",
  "password": "password123"
}
```

**Upload Image:**
```
POST http://localhost:8080/api/cars/1/image
Headers:
  Authorization: Bearer {token}
Body (form-data):
  file: [select image]
```

---

## ✅ Done!

Your Firebase Storage integration is ready! 🎉

See `FIREBASE_STORAGE_SETUP.md` for detailed documentation.
