# 🏗️ Car Rental System - Complete Operating Principles

## 📋 Table of Contents

1. [System Architecture](#system-architecture)
2. [Authentication & Authorization](#authentication--authorization)
3. [Database Structure](#database-structure)
4. [API Request Flow](#api-request-flow)
5. [Role-Based Access Control](#role-based-access-control)
6. [Business Logic Flows](#business-logic-flows)
7. [Frontend-Backend Communication](#frontend-backend-communication)
8. [Key Features Explained](#key-features-explained)

---

## 🏗️ System Architecture

### Technology Stack

**Backend:**
- Spring Boot 3.2.0 (Java 17)
- Spring Data JPA (Database ORM)
- Spring Security (Security framework)
- MySQL (Relational database)
- JWT (JSON Web Tokens for authentication)
- Firebase Admin SDK (Optional - for image storage)

**Frontend:**
- Flutter (Dart)
- HTTP package (API calls)
- SharedPreferences (Local storage)

### Architecture Pattern

```
┌─────────────────────────────────────────┐
│         Flutter Frontend                │
│  (Mobile App - Customer/Employee/       │
│   Manager Interfaces)                    │
└──────────────┬──────────────────────────┘
               │ HTTP/REST API
               │ JWT Authentication
               ▼
┌─────────────────────────────────────────┐
│      Spring Boot Backend                 │
│  ┌──────────────┐  ┌──────────────┐    │
│  │ Controllers  │  │   Services   │    │
│  │  (REST API)  │  │ (Business     │    │
│  │              │  │  Logic)       │    │
│  └──────┬───────┘  └──────┬───────┘    │
│         │                 │            │
│         └────────┬─────────┘            │
│                  │                      │
│         ┌────────▼─────────┐            │
│         │   Repositories   │            │
│         │   (Data Access)  │            │
│         └────────┬─────────┘            │
└──────────────────┼──────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────┐
│           MySQL Database                 │
│  (users, cars, bookings, employees,     │
│   favorites, locations, payments)      │
└─────────────────────────────────────────┘
```

### Layer Structure

1. **Controller Layer** - Handles HTTP requests/responses
2. **Service Layer** - Business logic (AuthService, EmployeeAssignmentService, FirebaseStorageService)
3. **Repository Layer** - Database access (JPA repositories)
4. **Entity Layer** - Database models (User, Car, Booking, etc.)

---

## 🔐 Authentication & Authorization

### Authentication Flow

#### Step 1: User Registration/Login

**Frontend:**
```dart
// User enters email and password
final result = await apiService.login(email, password);
```

**Backend (AuthController):**
```java
POST /api/auth/login
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Backend Process (AuthService):**
1. Find user by email in database
2. Verify password using BCrypt
3. Check if account is active
4. Generate JWT token containing:
   - User ID
   - Email (subject)
   - Role (customer/employee/manager)
   - Expiration time
5. Return token and user data

**JWT Token Structure:**
```json
{
  "sub": "user@example.com",
  "userId": 1,
  "role": "customer",
  "iat": 1234567890,
  "exp": 1234654290
}
```

#### Step 2: Token Storage

**Frontend:**
- Token saved in SharedPreferences
- User data saved locally
- Token included in all subsequent API calls

**Storage:**
```dart
await storageService.saveUserData(user, token);
// Saves: token, userId, role, name, email
```

#### Step 3: Using Token for API Calls

**Frontend:**
```dart
headers['Authorization'] = 'Bearer $token';
```

**Backend:**
- Each controller extracts token from `Authorization` header
- Uses `JwtUtil.extractUserId()` to get user ID
- Uses `JwtUtil.extractClaim()` to get role
- Validates token expiration

**Example (UserController):**
```java
String token = authHeader.substring(7); // Remove "Bearer "
Long userId = jwtUtil.extractUserId(token);
User.Role role = jwtUtil.extractClaim(token, claims -> claims.get("role"));
```

### Authorization (Role-Based)

**How It Works:**
1. Token contains user role
2. Backend extracts role from token
3. Controller checks role before allowing action
4. Returns 403 Forbidden if role insufficient

**Example:**
```java
// Only MANAGER can upload images
if (userRole != User.Role.manager) {
    return ResponseEntity.status(403)
        .body(Map.of("error", "Access denied"));
}
```

---

## 🗄️ Database Structure

### Core Entities

#### 1. **users** Table
```sql
- id (Primary Key)
- name
- email (Unique)
- phone
- password_hash (BCrypt encrypted)
- role (customer/employee/manager)
- is_active
- created_at
```

**Purpose:** Stores all user accounts (customers, employees, managers)

#### 2. **employees** Table
```sql
- user_id (Primary Key, Foreign Key → users.id)
- job_title
- hire_date
```

**Purpose:** Extends users with role='employee' (one-to-one relationship)

**Relationship:**
```
users (1) ────── (1) employees
```

#### 3. **cars** Table
```sql
- id (Primary Key)
- brand, model, year
- type (SUV/Sedan/etc.)
- plate_number (Unique)
- daily_price
- status (available/unavailable/maintenance)
- seats, transmission, fuel_type
- image_url (Firebase Storage URL)
- created_at
```

**Purpose:** Car inventory

#### 4. **bookings** Table
```sql
- id (Primary Key)
- customer_id (Foreign Key → users.id)
- car_id (Foreign Key → cars.id)
- pickup_location_id (Foreign Key → locations.id)
- dropoff_location_id (Foreign Key → locations.id)
- pickup_datetime, return_datetime
- total_days, total_price
- status (pending/confirmed/active/completed/cancelled)
- assigned_employee_id (Foreign Key → employees.user_id)
- created_at
```

**Purpose:** Rental bookings

**Relationships:**
```
users (1) ────── (N) bookings (customer)
cars (1) ────── (N) bookings
employees (1) ────── (N) bookings (assigned)
locations (1) ────── (N) bookings (pickup/dropoff)
```

#### 5. **favorites** Table
```sql
- id (Primary Key)
- user_id (Foreign Key → users.id)
- car_id (Foreign Key → cars.id)
- created_at
```

**Purpose:** Customer favorite cars (many-to-many relationship)

**Relationship:**
```
users (N) ────── (N) cars (via favorites)
```

#### 6. **locations** Table
```sql
- id (Primary Key)
- name, address, city
- latitude, longitude
```

**Purpose:** Pickup/dropoff locations

### Entity Relationships Diagram

```
┌─────────┐
│  users  │
└────┬────┘
     │
     ├──────────────┐
     │              │
     ▼              ▼
┌─────────┐    ┌──────────┐
│employees│    │bookings   │
└────┬────┘    └─────┬─────┘
     │               │
     └───────┬───────┘
             │
             ▼
         ┌──────┐
         │ cars │
         └───┬──┘
             │
             ▼
      ┌────────────┐
      │ favorites  │
      └────────────┘
```

---

## 🔄 API Request Flow

### Complete Request Lifecycle

#### Example: Customer Views Their Bookings

**Step 1: Frontend Initiates Request**
```dart
// Flutter app
final bookings = await apiService.getBookings(customerId: userId);
```

**Step 2: API Service Prepares Request**
```dart
// api_service.dart
final headers = await _getHeaders(); // Includes JWT token
final response = await http.get(
  Uri.parse('$baseUrl/bookings?customerId=$userId'),
  headers: headers,
);
```

**Step 3: HTTP Request Sent**
```http
GET http://localhost:8080/api/bookings?customerId=5
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Step 4: Backend Receives Request**
```java
// BookingController.java
@GetMapping
public ResponseEntity<?> getBookings(
    @RequestParam(required = false) Long customerId,
    ...
) {
    // Process request
}
```

**Step 5: Backend Extracts User Info (If Needed)**
```java
// Extract from JWT token
String token = request.getHeader("Authorization").substring(7);
Long loggedInUserId = jwtUtil.extractUserId(token);
User.Role userRole = // Extract role from token
```

**Step 6: Backend Queries Database**
```java
// Repository layer
List<Booking> bookings = bookingRepository.findByCustomer(customer);
```

**Step 7: Backend Processes Data**
```java
// Convert entities to DTOs
List<BookingResponse> responses = bookings.stream()
    .map(BookingResponse::fromEntity)
    .collect(Collectors.toList());
```

**Step 8: Backend Returns Response**
```json
[
  {
    "id": 1,
    "customer": {...},
    "car": {...},
    "status": "confirmed",
    ...
  }
]
```

**Step 9: Frontend Receives Response**
```dart
if (response.statusCode == 200) {
  final List<dynamic> data = jsonDecode(response.body);
  return data.map((json) => Booking.fromJson(json)).toList();
}
```

**Step 10: Frontend Updates UI**
```dart
setState(() {
  _bookings = bookings; // Update UI
});
```

---

## 🔒 Role-Based Access Control

### How RBAC Works

**Principle:** Each role has different permissions and sees different data.

#### 1. **CUSTOMER Role**

**What They Can Do:**
- ✅ Browse cars (all cars visible)
- ✅ Add/remove favorites
- ✅ Create bookings
- ✅ View own bookings only
- ✅ Update own profile

**What They Cannot Do:**
- ❌ Update booking status
- ❌ View other customers' bookings
- ❌ Access employee management
- ❌ Upload car images
- ❌ View statistics

**Data Isolation:**
```java
// Customer can only see their own bookings
if (customerId != null) {
    bookings = bookingRepository.findByCustomer(customer);
}
// Customer cannot query without customerId filter
```

#### 2. **EMPLOYEE Role**

**What They Can Do:**
- ✅ View assigned bookings only
- ✅ Update status of assigned bookings
- ✅ Browse cars (for reference)

**What They Cannot Do:**
- ❌ Create bookings
- ❌ View other employees' bookings
- ❌ View all bookings without filter
- ❌ Access favorites
- ❌ Manage employees
- ❌ Upload images

**Data Isolation:**
```java
// Employee sees only assigned bookings
List<Booking> bookings = bookingRepository
    .findByAssignedEmployee_UserId(employeeId);
```

#### 3. **MANAGER Role**

**What They Can Do:**
- ✅ View ALL bookings
- ✅ Update status of ANY booking
- ✅ Manage employees (CRUD)
- ✅ Upload car images
- ✅ View statistics
- ✅ Filter bookings by customer/employee/status

**What They Cannot Do:**
- ❌ Create bookings as customer (but can view all)
- ❌ Access favorites (customer-only feature)

**Full Access:**
```java
// Manager can see all bookings
List<Booking> bookings = bookingRepository.findAll();
// No restrictions
```

---

## 🔄 Business Logic Flows

### Flow 1: Customer Creates Booking

```
1. Customer browses cars
   API: GET /api/cars
   Response: List of available cars
   
2. Customer selects car
   Frontend: Shows car details
   
3. Customer fills booking form
   - Pickup date/time
   - Return date/time
   - Pickup location
   - Dropoff location
   - Calculates: total days, total price
   
4. Customer submits booking
   API: POST /api/bookings
   Body: {
     customerId: 5,
     carId: 1,
     pickupDatetime: "2026-01-25T10:00:00",
     returnDatetime: "2026-01-28T10:00:00",
     totalDays: 3,
     totalPrice: 150.00,
     ...
   }
   
5. Backend processes:
   - Validates car exists
   - Validates customer exists
   - Creates booking with status="pending"
   - Saves to database
   
6. Backend auto-assignment (if applicable):
   - If status="confirmed" or "active"
   - AND no employee assigned
   - Finds employee with least bookings
   - Assigns employee
   
7. Response returned:
   {
     id: 1,
     status: "pending",
     customer: {...},
     car: {...},
     ...
   }
   
8. Frontend updates:
   - Shows success message
   - Navigates to booking details
   - Updates booking list
```

### Flow 2: Employee Updates Booking Status

```
1. Employee logs in
   API: POST /api/auth/login
   Response: { token, user: { role: "employee" } }
   
2. Employee views dashboard
   API: GET /api/bookings/employee?employeeId=2
   Response: List of assigned bookings
   
3. Employee taps booking
   Frontend: Opens booking details screen
   
4. Employee updates status
   Frontend: Calls _updateStatus("confirmed")
   
5. API request:
   PATCH /api/bookings/1/status
   Body: { "status": "confirmed" }
   Headers: Authorization: Bearer {token}
   
6. Backend processes:
   - Extracts user ID from token
   - Validates booking exists
   - Updates status in database
   - Checks: assignedEmployee == null?
   - Checks: status == "confirmed" or "active"?
   - If both true: Auto-assigns employee
   
7. Auto-assignment logic:
   - Gets all employees
   - Counts bookings per employee
   - Finds employee with least bookings
   - Assigns to booking
   - Saves to database
   
8. Response:
   {
     id: 1,
     status: "confirmed",
     assignedEmployee: {
       userId: 2,
       user: { name: "Mohammed Employee" }
     }
   }
   
9. Frontend updates:
   - Status badge changes color
   - Success message shown
   - Booking details refreshed
```

### Flow 3: Manager Creates Employee

```
1. Manager logs in
   API: POST /api/auth/login
   Response: { token, user: { role: "manager" } }
   
2. Manager navigates to employee management
   Frontend: Shows employee list
   
3. Manager fills employee form
   - Name: "John Doe"
   - Email: "john@employee.com"
   - Password: "password123"
   - Job Title: "Customer Service"
   - Hire Date: "2026-01-01"
   
4. Manager submits
   API: POST /api/users/employees
   Body: {
     name: "John Doe",
     email: "john@employee.com",
     password: "password123",
     jobTitle: "Customer Service",
     hireDate: "2026-01-01"
   }
   Headers: Authorization: Bearer {manager_token}
   
5. Backend processes:
   - Validates required fields
   - Checks email uniqueness
   - Creates User entity:
     - role = "employee"
     - passwordHash = BCrypt(password)
     - isActive = true
   - Saves User to database
   - Creates Employee entity:
     - userId = savedUser.getId()
     - jobTitle = "Customer Service"
     - hireDate = "2026-01-01"
   - Saves Employee to database
   
6. Response:
   {
     id: 10,
     name: "John Doe",
     email: "john@employee.com",
     role: "employee",
     ...
   }
   
7. Frontend updates:
   - Employee added to list
   - Success message shown
   - Form cleared
```

---

## 📱 Frontend-Backend Communication

### Communication Pattern

**1. State Management:**
- Frontend stores user data locally (SharedPreferences)
- Token stored securely
- User role determines UI navigation

**2. API Calls:**
- All API calls include JWT token (except login/register)
- Token sent in `Authorization: Bearer {token}` header
- Backend validates token on each request

**3. Error Handling:**
- Frontend catches HTTP errors
- Shows user-friendly messages
- Handles 401 (Unauthorized) by redirecting to login

**4. Data Flow:**
```
User Action → Frontend → API Call → Backend → Database
                                    ↓
User Sees Result ← Frontend ← Response ← Backend
```

### Example: Complete Login Flow

```
1. User enters credentials
   Frontend: LoginScreen
   
2. Frontend calls API
   apiService.login(email, password)
   
3. HTTP Request
   POST /api/auth/login
   Body: { email, password }
   
4. Backend validates
   AuthService.login()
   - Finds user by email
   - Verifies password (BCrypt)
   - Checks isActive
   - Generates JWT token
   
5. Response
   {
     token: "eyJ...",
     user: { id, name, email, role }
   }
   
6. Frontend saves data
   storageService.saveUserData(user, token)
   - Saves token
   - Saves user ID
   - Saves role
   - Saves name, email
   
7. Frontend navigates
   - Checks user role
   - Navigates to appropriate home screen:
     - Customer → Home (Cars List)
     - Employee → Dashboard (Assigned Bookings)
     - Manager → Dashboard (All Bookings)
   
8. Subsequent API calls
   - All include: Authorization: Bearer {token}
   - Backend extracts user info from token
   - No need to send user ID separately
```

---

## 🎯 Key Features Explained

### 1. Auto-Employee Assignment

**When It Happens:**
- Booking status changes to `confirmed` OR `active`
- AND booking has no assigned employee

**How It Works:**
```java
// In BookingController.updateBookingStatus()
if (booking.getAssignedEmployee() == null && 
    (newStatus.equals("confirmed") || newStatus.equals("active"))) {
    employeeAssignmentService.assignEmployeeToBooking(booking);
}
```

**Assignment Logic:**
```java
// EmployeeAssignmentService
1. Get all employees
2. Count bookings per employee
3. Find employee with least bookings
4. Assign to booking
5. Save to database
```

**Purpose:** Distribute workload evenly among employees

### 2. Car Status Filtering

**Current Behavior:**
- API returns ALL cars by default
- Customer can filter by status

**Recommended:**
- API should return only `available` cars by default
- Unavailable/maintenance cars hidden from customers

**Implementation:**
```java
// Default to available
Car.CarStatus carStatus = (status != null) 
    ? Car.CarStatus.valueOf(status) 
    : Car.CarStatus.available; // Default
```

### 3. Booking Status Lifecycle

**Status Flow:**
```
pending → confirmed → active → completed
            ↓
        cancelled
```

**Who Can Change:**
- **pending → confirmed:** Employee or Manager
- **confirmed → active:** Employee or Manager
- **active → completed:** Employee or Manager
- **Any → cancelled:** Employee or Manager

**Auto-Assignment Trigger:**
- Status becomes `confirmed` → Auto-assigns employee
- Status becomes `active` → Auto-assigns employee (if not already assigned)

### 4. Employee Reassignment on Deletion

**When Manager Deletes Employee:**
1. Check if employee has assigned bookings
2. If yes:
   - Find all other employees
   - Find employee with least bookings
   - Reassign all bookings to that employee
   - Delete employee
3. If no:
   - Delete employee immediately

**Purpose:** Prevent orphaned bookings

### 5. Firebase Image Storage (Optional)

**How It Works:**
1. Manager uploads image via API
2. Backend validates:
   - File is image
   - File size ≤ 5MB
   - User is MANAGER
3. Backend uploads to Firebase Storage
4. Firebase returns public URL
5. Backend saves URL in `cars.image_url`
6. Frontend displays image from URL

**Storage Location:**
- Images stored in Firebase Storage (cloud)
- NOT in project code
- Public URLs accessible from anywhere

---

## 🔍 Data Flow Examples

### Example 1: Customer Views Cars

```
Customer Opens App
    ↓
Frontend: Calls GET /api/cars
    ↓
Backend: CarController.getCars()
    ↓
Backend: carRepository.findAll()
    ↓
Database: SELECT * FROM cars
    ↓
Backend: Returns List<Car>
    ↓
Frontend: Displays car cards
    ↓
Customer Sees: Car list with images, prices, details
```

### Example 2: Customer Creates Booking

```
Customer Selects Car
    ↓
Customer Fills Booking Form
    ↓
Frontend: Calls POST /api/bookings
    Body: { customerId, carId, dates, price, ... }
    ↓
Backend: BookingController.createBooking()
    ↓
Backend: Validates data
    ↓
Backend: Creates Booking entity
    - status = "pending"
    - assignedEmployee = null
    ↓
Backend: bookingRepository.save(booking)
    ↓
Database: INSERT INTO bookings (...)
    ↓
Backend: Returns BookingResponse
    ↓
Frontend: Shows success message
    ↓
Frontend: Navigates to booking details
```

### Example 3: Employee Confirms Booking

```
Employee Views Dashboard
    ↓
Employee Sees: Assigned bookings
    ↓
Employee Taps Booking
    ↓
Employee Taps "Check In"
    ↓
Frontend: Calls PATCH /api/bookings/1/status
    Body: { "status": "confirmed" }
    ↓
Backend: BookingController.updateBookingStatus()
    ↓
Backend: Updates status
    ↓
Backend: Checks auto-assignment conditions
    - assignedEmployee == null? ✅
    - status == "confirmed"? ✅
    ↓
Backend: EmployeeAssignmentService.assignEmployeeToBooking()
    ↓
Backend: Finds employee with least bookings
    ↓
Backend: Assigns employee to booking
    ↓
Backend: Saves to database
    ↓
Database: UPDATE bookings SET status='confirmed', assigned_employee_id=2
    ↓
Backend: Returns updated booking
    ↓
Frontend: Updates UI
    - Status badge: "Confirmed" (blue)
    - Shows assigned employee name
    - Success message
```

---

## 🔐 Security Implementation

### JWT Token Security

**Token Contains:**
- User ID (for data filtering)
- Email (subject)
- Role (for authorization)
- Expiration time (default: 24 hours)

**Token Validation:**
- Backend validates signature
- Checks expiration
- Extracts claims (userId, role)

**Token Usage:**
- Sent in every API request
- Stored securely in frontend
- Not stored in cookies (stateless)

### Password Security

**Encryption:**
- Passwords hashed with BCrypt
- Never stored in plain text
- One-way hashing (cannot decrypt)

**Process:**
```java
// Registration
passwordHash = passwordEncoder.encode(password);

// Login
passwordEncoder.matches(inputPassword, storedHash);
```

### Role-Based Security

**Implementation:**
- Role checked in each controller method
- Manual authorization (not Spring Security annotations)
- Returns 403 Forbidden if unauthorized

**Example:**
```java
// Only MANAGER can upload images
if (userRole != User.Role.manager) {
    return ResponseEntity.status(403)
        .body(Map.of("error", "Access denied"));
}
```

---

## 📊 Database Queries

### Common Queries

**1. Get Customer Bookings:**
```sql
SELECT * FROM bookings 
WHERE customer_id = 5;
```

**2. Get Employee Assigned Bookings:**
```sql
SELECT * FROM bookings 
WHERE assigned_employee_id = 2;
```

**3. Get Available Cars:**
```sql
SELECT * FROM cars 
WHERE status = 'available';
```

**4. Get Customer Favorites:**
```sql
SELECT c.* FROM cars c
INNER JOIN favorites f ON c.id = f.car_id
WHERE f.user_id = 5;
```

**5. Find Employee with Least Bookings:**
```sql
SELECT e.user_id, COUNT(b.id) as booking_count
FROM employees e
LEFT JOIN bookings b ON e.user_id = b.assigned_employee_id
GROUP BY e.user_id
ORDER BY booking_count ASC
LIMIT 1;
```

---

## 🎯 Complete System Workflow

### Customer Journey

```
1. Register/Login
   ↓
2. Browse Cars
   - Sees all available cars
   - Can search/filter
   - Can view car details
   ↓
3. Add to Favorites (Optional)
   - Saves car to favorites
   - Can view later
   ↓
4. Create Booking
   - Selects car
   - Chooses dates
   - Calculates price
   - Submits booking
   ↓
5. View Own Bookings
   - Sees booking status
   - Can view details
   ↓
6. Wait for Confirmation
   - Employee/Manager confirms
   - Status changes to "confirmed"
   - Employee assigned
```

### Employee Journey

```
1. Login
   ↓
2. View Dashboard
   - Sees assigned bookings
   - Sees booking status
   ↓
3. Open Booking Details
   - Views customer info
   - Views car details
   - Sees booking dates
   ↓
4. Update Status
   - "Check In" → confirmed
   - "Check Out" → completed
   - Or manual status selection
   ↓
5. System Auto-Assigns
   - If status becomes confirmed/active
   - Employee gets assigned automatically
```

### Manager Journey

```
1. Login
   ↓
2. View Dashboard
   - Sees ALL bookings
   - Can filter by status/customer/employee
   - Views statistics
   ↓
3. Manage Employees
   - Create new employees
   - Update employee info
   - Delete employees (with reassignment)
   ↓
4. Upload Car Images
   - Selects car
   - Uploads image
   - Image saved to Firebase
   - URL saved in database
   ↓
5. Monitor System
   - Views all bookings
   - Views statistics
   - Manages employees
```

---

## 🔄 State Management

### Frontend State

**Stored Locally:**
- JWT token
- User ID
- User role
- User name, email

**State Updates:**
- After login: Save user data
- After API calls: Update UI
- On navigation: Load fresh data

### Backend State

**Database State:**
- All data persisted in MySQL
- Transactions ensure data consistency
- Foreign keys maintain relationships

**In-Memory State:**
- JWT secret (from properties)
- Firebase configuration (optional)
- No session storage (stateless)

---

## 🎯 Key Design Principles

### 1. **Stateless Architecture**
- No server-side sessions
- JWT tokens contain all user info
- Each request is independent

### 2. **Role-Based Access Control**
- Permissions based on user role
- Data filtered by role
- Manual authorization checks

### 3. **Clean Architecture**
- Controllers handle HTTP
- Services handle business logic
- Repositories handle data access
- Entities represent database

### 4. **Separation of Concerns**
- Frontend: UI and user interaction
- Backend: Business logic and data
- Database: Data persistence

### 5. **Error Handling**
- Meaningful error messages
- Proper HTTP status codes
- Frontend shows user-friendly errors

---

## 📝 Summary

### How the System Works

1. **Authentication:**
   - User logs in → Gets JWT token
   - Token contains user ID and role
   - Token sent with every API request

2. **Authorization:**
   - Backend extracts role from token
   - Checks role before allowing action
   - Filters data based on role

3. **Data Flow:**
   - Frontend → API → Backend → Database
   - Backend processes and returns data
   - Frontend updates UI

4. **Business Logic:**
   - Auto-assignment distributes workload
   - Status changes trigger actions
   - Data isolation by role

5. **Security:**
   - Passwords encrypted (BCrypt)
   - JWT tokens for authentication
   - Role-based access control

---

**Your Car Rental System operates on these principles! 🚀**
