# Fix: Profile Screen - User Data Not Displayed

## Problem

When opening the Profile page, user data is NOT displayed:
- Fields (name, email, phone) are empty
- Role shows "N/A"
- Even though the user is already logged in successfully

## Root Causes Identified

### Issue 1: Backend `/api/users/me` Endpoint Broken
**Problem:**
- The endpoint was hardcoded to return user with ID 1
- It didn't extract the actual logged-in user from JWT token
- Result: Always returned wrong user or failed

**Before (Broken):**
```java
@GetMapping("/me")
public ResponseEntity<User> getCurrentUser(@RequestHeader String token) {
    // Hardcoded to return user ID 1
    Optional<User> user = userRepository.findById(1L);
    return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
}
```

### Issue 2: StorageService Doesn't Store Phone
**Problem:**
- `saveUserData()` method didn't save phone number
- Even if fallback to stored data, phone would be missing

**Before (Broken):**
```dart
Future<void> saveUserData(User user, String token) async {
  // ... saves name, email, role
  // ❌ Phone is NOT saved
}
```

### Issue 3: Profile Screen No Fallback
**Problem:**
- If API call fails, Profile screen shows empty
- No fallback to stored user data
- User sees "N/A" for role and empty fields

**Before (Broken):**
```dart
Future<void> _loadUserData() async {
  final user = await _apiService.getCurrentUser();
  if (user != null) {
    // Set user data
  }
  // ❌ No fallback if API fails
}
```

## Solution Implemented

### 1. Fixed Backend JWT Token Extraction
**File:** `src/main/java/com/carrental/config/JwtUtil.java`

Added method to extract user ID from JWT token:
```java
public Long extractUserId(String token) {
    try {
        Claims claims = extractAllClaims(token);
        Object userIdObj = claims.get("userId");
        // Handle different number types
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        return null;
    } catch (Exception e) {
        return null;
    }
}
```

### 2. Fixed UserController to Extract User from Token
**File:** `src/main/java/com/carrental/controller/UserController.java`

Updated `getCurrentUser()` to:
- Extract token from Authorization header
- Extract user ID from JWT token
- Return the actual logged-in user

**After (Fixed):**
```java
@GetMapping("/me")
public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "Authorization") String authHeader) {
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
    }

    String token = authHeader.substring(7); // Remove "Bearer " prefix
    Long userId = jwtUtil.extractUserId(token);

    if (userId == null) {
        return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
    }

    Optional<User> userOpt = userRepository.findById(userId);
    if (userOpt.isPresent()) {
        return ResponseEntity.ok(userOpt.get());
    } else {
        return ResponseEntity.notFound().build();
    }
}
```

### 3. Updated StorageService to Store Phone
**File:** `flutter_application_1/lib/services/storage_service.dart`

- Added `_userPhoneKey` constant
- Updated `saveUserData()` to save phone number
- Added `getStoredUser()` method to retrieve full user object

**After (Fixed):**
```dart
Future<void> saveUserData(User user, String token) async {
  // ... existing code
  if (user.phone != null) {
    await prefs.setString(_userPhoneKey, user.phone!);
  }
}

Future<User?> getStoredUser() async {
  // Returns full User object from stored data
  return User(
    id: userId,
    name: name,
    email: email,
    phone: phone,
    role: role,
    isActive: true,
  );
}
```

### 4. Updated Profile Screen with Fallback
**File:** `flutter_application_1/lib/screens/auth/profile_screen.dart`

Updated `_loadUserData()` to:
- Try API first (get latest data)
- Fallback to stored data if API fails
- Always show user data (never empty)

**After (Fixed):**
```dart
Future<void> _loadUserData() async {
  try {
    // Try API first
    final user = await _apiService.getCurrentUser();
    if (user != null) {
      // Set user data from API
      // Update stored data
    } else {
      // Fallback to stored data
      final storedUser = await _storageService.getStoredUser();
      if (storedUser != null) {
        // Set user data from storage
      }
    }
  } catch (e) {
    // Fallback to stored data on error
    final storedUser = await _storageService.getStoredUser();
    if (storedUser != null) {
      // Set user data from storage
    }
  }
}
```

## What Changed

### Before (Broken):
1. **Backend:** Always returned user ID 1 (wrong user)
2. **Storage:** Phone number not saved
3. **Profile Screen:** No fallback, shows empty if API fails

**Result:**
- Profile shows empty fields
- Role shows "N/A"
- Phone is missing

### After (Fixed):
1. **Backend:** Extracts actual user from JWT token
2. **Storage:** Phone number saved and retrieved
3. **Profile Screen:** Falls back to stored data if API fails

**Result:**
- Profile shows correct user data
- Role displays correctly (customer/employee/manager)
- Phone number is available
- Avatar letter based on user's name

## Files Modified

1. ✅ **Updated:** `src/main/java/com/carrental/config/JwtUtil.java`
   - Added `extractUserId()` method

2. ✅ **Updated:** `src/main/java/com/carrental/controller/UserController.java`
   - Fixed `getCurrentUser()` to extract user from JWT token
   - Added proper error handling

3. ✅ **Updated:** `flutter_application_1/lib/services/storage_service.dart`
   - Added phone number storage
   - Added `getStoredUser()` method

4. ✅ **Updated:** `flutter_application_1/lib/screens/auth/profile_screen.dart`
   - Added fallback to stored data
   - Improved error handling

## Verification Steps

### Step 1: Test Backend API

**Use Postman:**
```
GET http://localhost:8080/api/users/me
Headers: 
  Authorization: Bearer YOUR_TOKEN
```

**Expected Response:**
```json
{
  "id": 5,
  "name": "Ahmed",
  "email": "ahmed@customer.com",
  "phone": "+1234567890",
  "role": "customer",
  "isActive": true,
  ...
}
```

**Verify:**
- ✅ Returns the correct logged-in user (not user ID 1)
- ✅ All fields are present (name, email, phone, role)

### Step 2: Test Flutter App

1. **Restart backend** (to load JWT extraction fix)
2. **Open Flutter app**
3. **Login as any user**
4. **Navigate to Profile screen**
5. **Expected:**
   - ✅ Name displays correctly
   - ✅ Email displays correctly
   - ✅ Phone displays correctly (if available)
   - ✅ Role displays correctly (customer/employee/manager, not "N/A")
   - ✅ Avatar letter is based on user's name

### Step 3: Test Fallback

1. **Disconnect internet** (or stop backend)
2. **Open Profile screen**
3. **Expected:**
   - ✅ Still shows user data from stored cache
   - ✅ All fields populated (name, email, phone, role)

## Expected Behavior

### Profile Screen Display:
- **Name:** User's full name (e.g., "Ahmed Ali")
- **Email:** User's email (e.g., "ahmed@customer.com")
- **Phone:** User's phone number (e.g., "+1234567890") or empty if not set
- **Role:** User's role (e.g., "customer", "employee", "manager") - NOT "N/A"
- **Avatar:** First letter of user's name (e.g., "A" for Ahmed)

## Summary

The fix ensures:
- ✅ Backend extracts actual logged-in user from JWT token
- ✅ Phone number is stored and retrieved correctly
- ✅ Profile screen always shows user data (API or fallback)
- ✅ Role displays correctly instead of "N/A"
- ✅ Avatar letter is based on user's name

**After restarting the backend, Profile screen should now display all user data correctly!** 🎉

## Important Notes

### JWT Token Structure
The JWT token contains:
- `subject`: User's email
- `userId`: User's ID (Long)
- `role`: User's role (String)

The `extractUserId()` method extracts the `userId` claim from the token.

### Fallback Strategy
1. **Primary:** Load from API (`/api/users/me`) - gets latest data
2. **Fallback:** Load from StorageService - uses cached data if API fails
3. **Error:** Show error message only if both fail

This ensures the Profile screen always shows data when possible.

## Quick Test

1. **Restart backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Test API in Postman:**
   ```
   GET http://localhost:8080/api/users/me
   Headers: Authorization: Bearer YOUR_TOKEN
   ```
   - Verify response has correct user (not user ID 1)

3. **Open Flutter app:**
   - Login as any user
   - Go to Profile screen
   - ✅ All fields should display correctly!

---

## If Still Not Working

1. **Check backend logs:**
   - Verify JWT token is being parsed correctly
   - Check for any errors when calling `/api/users/me`

2. **Verify JWT token:**
   - Check if token contains `userId` claim
   - Verify token is not expired

3. **Check Flutter console:**
   - Verify API call is made
   - Check if stored user data exists
   - Look for any parsing errors

Share the results and we can fix any remaining issues!
