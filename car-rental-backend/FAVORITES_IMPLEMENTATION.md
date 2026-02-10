# Favorites Feature Implementation

## Overview

Complete implementation of the favorites feature allowing users to save and manage their favorite cars.

---

## Backend Implementation

### 1. Database Schema

**Table: `favorites`**
```sql
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    car_id BIGINT NOT NULL,
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (car_id) REFERENCES cars(id),
    UNIQUE KEY unique_user_car (user_id, car_id)
);
```

### 2. Entity: Favorite.java

**File:** `src/main/java/com/carrental/entity/Favorite.java`

- `id` - Primary key
- `user` - ManyToOne relationship to User
- `car` - ManyToOne relationship to Car
- `createdAt` - Timestamp
- Unique constraint on (user_id, car_id) to prevent duplicates

### 3. Repository: FavoriteRepository.java

**File:** `src/main/java/com/carrental/repository/FavoriteRepository.java`

Methods:
- `findByUser(User user)` - Find all favorites for a user
- `findByUserAndCar(User, Car)` - Find specific favorite
- `existsByUserAndCar(User, Car)` - Check if favorite exists
- `deleteByUserAndCar(User, Car)` - Remove favorite

### 4. Controller: FavoriteController.java

**File:** `src/main/java/com/carrental/controller/FavoriteController.java`

**Endpoints:**

1. **GET /api/favorites**
   - Returns list of user's favorite cars
   - Extracts user from JWT token
   - Returns `List<CarResponse>`

2. **POST /api/favorites/{carId}**
   - Adds car to favorites
   - Validates user and car exist
   - Prevents duplicates
   - Returns success message

3. **DELETE /api/favorites/{carId}**
   - Removes car from favorites
   - Validates user and car exist
   - Returns success message

4. **GET /api/favorites/{carId}/check**
   - Checks if car is in user's favorites
   - Returns `{"isFavorite": true/false}`
   - Used for UI state management

---

## Frontend Implementation

### 1. API Service Methods

**File:** `flutter_application_1/lib/services/api_service.dart`

Added methods:
- `getFavorites()` - Fetch user's favorite cars
- `addFavorite(int carId)` - Add car to favorites
- `removeFavorite(int carId)` - Remove car from favorites
- `checkFavorite(int carId)` - Check if car is favorite

### 2. Favorites Screen

**File:** `flutter_application_1/lib/screens/customer/favorites_screen.dart`

**Features:**
- Fetches favorites on screen load
- Displays list of favorite cars with:
  - Car image
  - Car name and details
  - Daily price
  - Remove favorite button
- Shows empty state when no favorites
- Handles remove favorite action

### 3. Car Cards with Heart Icon

**File:** `flutter_application_1/lib/screens/customer/cars_list_screen.dart`

**Features:**
- Converted `_CarCard` to `StatefulWidget`
- Added heart icon in top-right corner
- Empty heart (outline) = not favorite
- Filled heart (red) = favorite
- Toggles favorite on tap
- Shows loading state during API call
- Updates UI immediately after toggle

### 4. Car Details Screen

**File:** `flutter_application_1/lib/screens/customer/car_details_screen.dart`

**Features:**
- Added favorite icon in AppBar
- Checks favorite status on load
- Toggles favorite on tap
- Shows loading state during API call
- Updates UI immediately after toggle

---

## API Endpoints

### Base URL: `http://localhost:8080/api/favorites`

### 1. Get Favorites
```
GET /api/favorites
Headers: Authorization: Bearer {token}
Response: [CarResponse, ...]
```

### 2. Add Favorite
```
POST /api/favorites/{carId}
Headers: Authorization: Bearer {token}
Response: {"message": "Car added to favorites"}
```

### 3. Remove Favorite
```
DELETE /api/favorites/{carId}
Headers: Authorization: Bearer {token}
Response: {"message": "Car removed from favorites"}
```

### 4. Check Favorite
```
GET /api/favorites/{carId}/check
Headers: Authorization: Bearer {token}
Response: {"isFavorite": true/false}
```

---

## User Flow

1. **Viewing Cars:**
   - User sees cars in list with heart icons
   - Empty heart = not favorite
   - Filled heart = favorite

2. **Adding Favorite:**
   - User taps empty heart icon
   - API call to POST /api/favorites/{carId}
   - Heart icon updates to filled (red)
   - Success message shown

3. **Removing Favorite:**
   - User taps filled heart icon
   - API call to DELETE /api/favorites/{carId}
   - Heart icon updates to empty
   - Success message shown

4. **Viewing Favorites:**
   - User navigates to Favorites screen
   - API call to GET /api/favorites
   - List of favorite cars displayed
   - User can remove favorites from list

---

## Database Setup

The favorites table will be created automatically by JPA/Hibernate when the application starts.

**Manual SQL (if needed):**
```sql
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    car_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (car_id) REFERENCES cars(id),
    UNIQUE KEY unique_user_car (user_id, car_id)
);
```

---

## Testing

### Backend Testing (Postman)

1. **Get Favorites:**
   ```
   GET http://localhost:8080/api/favorites
   Headers: Authorization: Bearer {token}
   ```

2. **Add Favorite:**
   ```
   POST http://localhost:8080/api/favorites/1
   Headers: Authorization: Bearer {token}
   ```

3. **Remove Favorite:**
   ```
   DELETE http://localhost:8080/api/favorites/1
   Headers: Authorization: Bearer {token}
   ```

4. **Check Favorite:**
   ```
   GET http://localhost:8080/api/favorites/1/check
   Headers: Authorization: Bearer {token}
   ```

### Flutter Testing

1. **Login as customer**
2. **Navigate to Cars List**
3. **Tap heart icon on a car** - Should add to favorites
4. **Navigate to Favorites screen** - Should show the car
5. **Tap heart icon again** - Should remove from favorites
6. **Navigate to Car Details** - Heart icon should reflect favorite status

---

## Files Created/Modified

### Backend:
1. ✅ **Created:** `src/main/java/com/carrental/entity/Favorite.java`
2. ✅ **Created:** `src/main/java/com/carrental/repository/FavoriteRepository.java`
3. ✅ **Created:** `src/main/java/com/carrental/controller/FavoriteController.java`

### Frontend:
1. ✅ **Updated:** `flutter_application_1/lib/services/api_service.dart`
   - Added favorites API methods

2. ✅ **Updated:** `flutter_application_1/lib/screens/customer/favorites_screen.dart`
   - Implemented fetch and display favorites
   - Added remove favorite functionality

3. ✅ **Updated:** `flutter_application_1/lib/screens/customer/cars_list_screen.dart`
   - Added heart icon to car cards
   - Implemented toggle favorite functionality

4. ✅ **Updated:** `flutter_application_1/lib/screens/customer/car_details_screen.dart`
   - Added heart icon to AppBar
   - Implemented toggle favorite functionality

---

## Summary

The favorites feature is now fully implemented:

- ✅ Backend endpoints for add/remove/get favorites
- ✅ Database table with proper relationships
- ✅ Flutter UI with heart icons
- ✅ Favorites screen displays saved cars
- ✅ Real-time UI updates after add/remove
- ✅ Proper error handling and loading states

**After restarting the backend, the favorites feature should work end-to-end!** 🎉
