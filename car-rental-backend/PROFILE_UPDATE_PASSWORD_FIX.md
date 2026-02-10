# Profile Update Password Fix

## Problem

When updating user profile, the error occurred:
```
Column 'password_hash' cannot be null
```

## Root Cause

1. **Flutter sends:** User object with `name`, `email`, `phone` (no `passwordHash`)
2. **Backend receives:** User entity with `passwordHash = null`
3. **Backend saves:** Tries to update all fields including `passwordHash = null`
4. **Database rejects:** `password_hash` column is NOT NULL

## Solution

### 1. Created UserUpdateRequest DTO
**File:** `src/main/java/com/carrental/dto/UserUpdateRequest.java`

This DTO only includes updatable fields:
- `name` (String)
- `email` (String)
- `phone` (String, optional)
- **Excludes:** `passwordHash`, `role`, `isActive`, `createdAt`, `id`

### 2. Updated UserController
**File:** `src/main/java/com/carrental/controller/UserController.java`

The `updateProfile` method now:
1. Accepts `UserUpdateRequest` instead of `User` entity
2. **Loads existing user** from database using JWT token
3. **Updates only allowed fields** (name, email, phone)
4. **Preserves protected fields:**
   - `passwordHash` - remains unchanged
   - `role` - remains unchanged
   - `isActive` - remains unchanged
   - `createdAt` - remains unchanged
5. **Validates email uniqueness** (if email is changed)
6. Saves updated user

**Key Changes:**
```java
// Load existing user
User existingUser = userRepository.findById(userId).get();

// Update only allowed fields
existingUser.setName(request.getName());
existingUser.setEmail(request.getEmail());
existingUser.setPhone(request.getPhone());

// password_hash, role, isActive, createdAt are preserved
// No need to set them - they remain unchanged

// Save
userRepository.save(existingUser);
```

### 3. Updated Flutter User Model
**File:** `flutter_application_1/lib/models/user.dart`

Added new method `toJsonForUpdate()`:
- Excludes `passwordHash`, `id`, `role`, `isActive`, `createdAt`
- Only includes: `name`, `email`, `phone`
- Used specifically for profile updates

### 4. Updated Flutter API Service
**File:** `flutter_application_1/lib/services/api_service.dart`

Changed `updateProfile()` to use `toJsonForUpdate()`:
```dart
body: jsonEncode(user.toJsonForUpdate()), // Instead of user.toJson()
```

## What Changed

### Before (Broken):
```java
@PutMapping("/me")
public ResponseEntity<?> updateProfile(@RequestBody User user) {
    // User object has passwordHash = null
    User updated = userRepository.save(user); // ❌ Tries to set passwordHash = null
}
```

### After (Fixed):
```java
@PutMapping("/me")
public ResponseEntity<?> updateProfile(@RequestBody UserUpdateRequest request) {
    // Load existing user
    User existingUser = userRepository.findById(userId).get();
    
    // Update only name, email, phone
    existingUser.setName(request.getName());
    existingUser.setEmail(request.getEmail());
    existingUser.setPhone(request.getPhone());
    
    // password_hash is preserved from existingUser ✅
    // No attempt to set it to null
    
    userRepository.save(existingUser); // ✅ Works!
}
```

## Protected Fields

The following fields are **NOT** updated via profile update:
- ✅ `passwordHash` - Use separate change password endpoint
- ✅ `role` - Cannot be changed by user
- ✅ `isActive` - Admin/manager only
- ✅ `createdAt` - Immutable
- ✅ `id` - Immutable

## Email Uniqueness Validation

When updating email:
- Checks if new email is already taken by another user
- Returns error if email is in use
- Allows same user to keep their current email

## Testing

### Test Scenario:
1. **Login as any user** (customer/employee/manager)
2. **Open Profile screen**
3. **Click Edit**
4. **Update name, email, or phone**
5. **Click Save**
6. **Expected:**
   - ✅ Profile updated successfully
   - ✅ No "password_hash cannot be null" error
   - ✅ Password remains unchanged
   - ✅ Role remains unchanged

### Verify in Database:
```sql
-- Check password_hash is preserved
SELECT id, name, email, phone, password_hash, role 
FROM users 
WHERE email = 'updated@email.com';
```

**Expected:** `password_hash` should have the same value as before update

## Files Modified

1. ✅ **Created:** `src/main/java/com/carrental/dto/UserUpdateRequest.java`
2. ✅ **Updated:** `src/main/java/com/carrental/controller/UserController.java`
   - Changed `@RequestBody User` to `@RequestBody UserUpdateRequest`
   - Added logic to load existing user and preserve password_hash
   - Added email uniqueness validation
3. ✅ **Updated:** `flutter_application_1/lib/models/user.dart`
   - Added `toJsonForUpdate()` method
4. ✅ **Updated:** `flutter_application_1/lib/services/api_service.dart`
   - Changed to use `toJsonForUpdate()` for profile updates

## Future Enhancement: Change Password Endpoint

For changing password, create a separate endpoint:
```
POST /api/users/me/change-password
Body: {
  "currentPassword": "...",
  "newPassword": "..."
}
```

This keeps password changes separate from profile updates.

## Summary

The fix ensures:
- ✅ Profile update only updates: name, email, phone
- ✅ `password_hash` is preserved (never set to null)
- ✅ `role` and `isActive` are preserved
- ✅ Email uniqueness is validated
- ✅ No SQL errors
- ✅ Works for all roles (customer/employee/manager)

**Profile update should now work correctly!** 🎉
