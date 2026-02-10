# 🚗 Car Rental System - Complete Explanation

## 📋 Table of Contents
1. [System Overview](#system-overview)
2. [Authentication & Authorization](#authentication--authorization)
3. [Customer Role - Complete Workflow](#customer-role---complete-workflow)
4. [Employee Role - Complete Workflow](#employee-role---complete-workflow)
5. [Manager Role - Complete Workflow](#manager-role---complete-workflow)
6. [Database Structure](#database-structure)
7. [API Endpoints by Role](#api-endpoints-by-role)
8. [Business Logic Flows](#business-logic-flows)

---

## 🏗️ System Overview

### Architecture
- **Backend:** Spring Boot 3.x (Java)
- **Frontend:** Flutter (Dart)
- **Database:** MySQL
- **Authentication:** JWT (JSON Web Tokens)
- **Storage:** Firebase Storage (optional, for car images)

### User Roles
The system has **3 distinct roles** with different permissions:

1. **CUSTOMER** 👤 - End users who rent cars
2. **EMPLOYEE** 👨‍💼 - Staff who manage bookings
3. **MANAGER** 👔 - Administrators with full access

---

## 🔐 Authentication & Authorization

### How Authentication Works

1. **Registration/Login:**
   ```
   POST /api/auth/register
   POST /api/auth/login
   ```
   - User provides email and password
   - Backend validates credentials
   - Returns JWT token containing:
     - User ID
     - User Role (customer/employee/manager)
     - Expiration time

2. **Token Usage:**
   - Frontend stores JWT token
   - Sends token in `Authorization: Bearer {token}` header
   - Backend extracts user info from token
   - Validates token on each request

3. **Role-Based Access:**
   - Each endpoint checks user role from JWT
   - Different roles see different data
   - Unauthorized access returns 403 Forbidden

---

## 👤 CUSTOMER Role - Complete Workflow

### What Customers Can Do

#### 1. **Browse Cars** 🚗
- **Endpoint:** `GET /api/cars`
- **Access:** Public (no authentication required)
- **Features:**
  - View all available cars
  - Search by name/brand/model
  - Filter by type (SUV, Sedan, etc.)
  - Filter by status (available/unavailable)
  - See car details: price, seats, transmission, fuel type, image

**Example Flow:**
```
Customer opens app → Sees car list → Taps car → Views details
```

#### 2. **Manage Favorites** ❤️
- **Endpoints:**
  - `GET /api/favorites` - Get all favorite cars
  - `POST /api/favorites/{carId}` - Add car to favorites
  - `DELETE /api/favorites/{carId}` - Remove from favorites
  - `GET /api/favorites/{carId}/check` - Check if car is favorite
- **Access:** Requires authentication (JWT token)
- **Features:**
  - Save favorite cars for quick access
  - Heart icon on car cards
  - View all favorites in dedicated screen

**Example Flow:**
```
Customer views car → Taps heart icon → Car added to favorites
Customer goes to Favorites tab → Sees all saved cars
```

#### 3. **Create Bookings** 📅
- **Endpoint:** `POST /api/bookings`
- **Access:** Requires authentication
- **Request Body:**
  ```json
  {
    "customerId": 1,
    "carId": 5,
    "pickupDatetime": "2026-01-25T10:00:00",
    "returnDatetime": "2026-01-28T10:00:00",
    "totalDays": 3,
    "totalPrice": 450.00,
    "pickupLocationText": "Airport Terminal 1",
    "dropoffLocationText": "City Center"
  }
  ```
- **What Happens:**
  1. System validates car availability
  2. Creates booking with status `pending`
  3. Auto-assigns employee if status is `confirmed` or `active`
  4. Returns booking details

**Example Flow:**
```
Customer selects car → Chooses dates → Calculates price
→ Fills pickup/dropoff locations → Submits booking
→ Booking created with status "pending"
```

#### 4. **View Own Bookings** 📋
- **Endpoint:** `GET /api/bookings?customerId={id}`
- **Access:** Requires authentication, can only see own bookings
- **Features:**
  - View all bookings created by customer
  - Filter by status (pending/confirmed/active/completed/cancelled)
  - See booking details: car, dates, price, status, assigned employee

**Example Flow:**
```
Customer goes to "My Bookings" tab → Sees list of bookings
→ Taps booking → Views full details
```

#### 5. **View Booking Details** 🔍
- **Endpoint:** `GET /api/bookings/{id}`
- **Access:** Requires authentication, can only view own bookings
- **Returns:**
  - Full booking information
  - Car details
  - Customer information
  - Assigned employee (if any)
  - Location details

#### 6. **Update Profile** 👤
- **Endpoints:**
  - `GET /api/users/me` - Get current user info
  - `PUT /api/users/me` - Update profile
- **Access:** Requires authentication
- **Can Update:**
  - Name
  - Email (must be unique)
  - Phone number
- **Cannot Update:**
  - Password (separate endpoint)
  - Role (only manager can change)
  - ID

### What Customers CANNOT Do

❌ **Cannot:**
- Update booking status (only employees/managers can)
- View other customers' bookings
- Access employee management
- View statistics/dashboard
- Upload car images
- Create/update/delete employees
- View all bookings without filter

---

## 👨‍💼 EMPLOYEE Role - Complete Workflow

### What Employees Can Do

#### 1. **View Assigned Bookings** 📋
- **Endpoint:** `GET /api/bookings/employee?employeeId={id}`
- **Access:** Requires authentication
- **Features:**
  - View only bookings assigned to them
  - See booking status
  - View customer and car details
  - Filter by status

**Example Flow:**
```
Employee logs in → Dashboard shows assigned bookings
→ Taps booking → Views details → Updates status
```

#### 2. **Update Booking Status** ✅
- **Endpoint:** `PATCH /api/bookings/{id}/status`
- **Access:** Requires authentication
- **Request Body:**
  ```json
  {
    "status": "confirmed"
  }
  ```
- **Status Flow:**
  ```
  pending → confirmed → active → completed
                ↓
            cancelled
  ```
- **What Happens:**
  1. Employee updates status
  2. If status becomes `confirmed` or `active` and no employee assigned, system auto-assigns
  3. Booking is updated in database

**Example Flow:**
```
Employee sees pending booking → Reviews details
→ Changes status to "confirmed" → System auto-assigns employee
→ Booking now shows as "confirmed" with assigned employee
```

#### 3. **View All Bookings (with filters)** 📊
- **Endpoint:** `GET /api/bookings?employeeId={id}&status={status}`
- **Access:** Requires authentication
- **Features:**
  - View bookings assigned to specific employee
  - Filter by status
  - See all booking details

#### 4. **Browse Cars** 🚗
- **Endpoint:** `GET /api/cars`
- **Access:** Public (same as customers)
- **Purpose:** Employees can view cars to understand what customers are booking

#### 5. **View Profile** 👤
- **Endpoints:**
  - `GET /api/users/me` - Get own profile
  - `PUT /api/users/me` - Update own profile
- **Access:** Requires authentication

### What Employees CANNOT Do

❌ **Cannot:**
- Create bookings (only customers can)
- View other employees' bookings (unless manager)
- Access favorites (customer-only feature)
- View statistics/dashboard
- Manage employees (create/update/delete)
- Upload car images
- View all bookings without filter (only managers can)

### Employee Assignment Logic

**Automatic Assignment:**
- When booking status changes to `confirmed` or `active`
- System finds employee with **least bookings**
- Assigns that employee to the booking
- Ensures fair workload distribution

**Example:**
```
Employee A: 5 bookings
Employee B: 3 bookings
Employee C: 2 bookings

New booking → Assigned to Employee C (least bookings)
```

---

## 👔 MANAGER Role - Complete Workflow

### What Managers Can Do

#### 1. **View All Bookings** 📊
- **Endpoint:** `GET /api/bookings`
- **Access:** Requires authentication, manager role
- **Features:**
  - View ALL bookings (no filter required)
  - Filter by customer: `?customerId={id}`
  - Filter by employee: `?employeeId={id}`
  - Filter by status: `?status={status}`
  - See complete booking overview

**Example Flow:**
```
Manager logs in → Dashboard shows all bookings
→ Can filter by customer, employee, or status
→ Views any booking details
```

#### 2. **Update Any Booking Status** ✅
- **Endpoint:** `PATCH /api/bookings/{id}/status`
- **Access:** Requires authentication, manager role
- **Features:**
  - Update status of any booking
  - Override employee assignments
  - Manage booking lifecycle

#### 3. **Manage Employees** 👥
- **Endpoints:**
  - `GET /api/users/employees` - List all employees
  - `POST /api/users/employees` - Create new employee
  - `PUT /api/users/employees/{id}` - Update employee
  - `DELETE /api/users/employees/{id}` - Delete employee
- **Access:** Requires authentication, manager role only
- **Features:**
  - Create employee accounts
  - Update employee information
  - Delete employees (with booking reassignment)
  - View all employees

**Create Employee Request:**
```json
{
  "name": "John Doe",
  "email": "john@employee.com",
  "password": "password123",
  "phone": "1234567890",
  "jobTitle": "Customer Service",
  "hireDate": "2026-01-01"
}
```

**Delete Employee Logic:**
- If employee has assigned bookings:
  - System finds employee with least bookings
  - Reassigns all bookings to that employee
  - Then deletes the employee
- If no bookings: Deletes immediately

#### 4. **View Statistics** 📈
- **Endpoint:** `GET /api/statistics`
- **Access:** Public (but typically manager-only in UI)
- **Returns:**
  ```json
  {
    "customers": 150,
    "employees": 10,
    "cars": 50,
    "totalBookings": 500,
    "activeBookings": 25,
    "cancelledBookings": 30
  }
  ```
- **Purpose:** Dashboard overview for managers

#### 5. **Upload Car Images** 🖼️
- **Endpoint:** `POST /api/cars/{id}/image`
- **Access:** Requires authentication, manager role only
- **Request:** Multipart form data with image file
- **Features:**
  - Upload car images to Firebase Storage
  - Update car's `imageUrl` in database
  - Validates file type (images only)
  - Validates file size (max 5MB)
  - Deletes old image if replacing

**Example Flow:**
```
Manager views car → Taps "Upload Image" → Selects image
→ Image uploaded to Firebase → URL saved to database
→ Car now displays image
```

#### 6. **Browse Cars** 🚗
- **Endpoint:** `GET /api/cars`
- **Access:** Public
- **Purpose:** View and manage car inventory

#### 7. **View Profile** 👤
- **Endpoints:**
  - `GET /api/users/me` - Get own profile
  - `PUT /api/users/me` - Update own profile
- **Access:** Requires authentication

### What Managers CANNOT Do

❌ **Cannot:**
- Create bookings as customer (but can view all)
- Access favorites (customer-only feature)
- Change their own role (security measure)

---

## 🗄️ Database Structure

### Core Tables

#### 1. **users** (All user accounts)
```sql
- id (Primary Key)
- name
- email (Unique)
- phone
- password_hash
- role (customer/employee/manager)
- is_active
- created_at
```

#### 2. **employees** (Employee-specific data)
```sql
- user_id (Primary Key, Foreign Key to users)
- job_title
- hire_date
```

**Relationship:** One-to-One with users (only for role='employee')

#### 3. **cars** (Car inventory)
```sql
- id (Primary Key)
- brand
- model
- year
- type (SUV/Sedan/Hatchback/Coupe/Van/Pickup)
- plate_number (Unique)
- daily_price
- status (available/unavailable/maintenance)
- seats
- transmission (automatic/manual)
- fuel_type (gasoline/diesel/hybrid/electric)
- image_url
- created_at
```

#### 4. **bookings** (Rental bookings)
```sql
- id (Primary Key)
- customer_id (Foreign Key to users)
- car_id (Foreign Key to cars)
- pickup_location_id (Foreign Key to locations)
- dropoff_location_id (Foreign Key to locations)
- pickup_location_text
- dropoff_location_text
- pickup_datetime
- return_datetime
- total_days
- total_price
- status (pending/confirmed/active/completed/cancelled)
- assigned_employee_id (Foreign Key to employees)
- created_at
```

#### 5. **favorites** (Customer favorite cars)
```sql
- id (Primary Key)
- user_id (Foreign Key to users)
- car_id (Foreign Key to cars)
- created_at
```

**Relationship:** Many-to-Many between users and cars (customer-only)

#### 6. **locations** (Pickup/dropoff locations)
```sql
- id (Primary Key)
- name
- address
- city
- latitude
- longitude
```

---

## 🔌 API Endpoints by Role

### Public Endpoints (No Authentication)
- `GET /api/cars` - View all cars
- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Register (creates customer by default)
- `GET /api/statistics` - View statistics

### Customer Endpoints (Requires JWT, Customer Role)
- `GET /api/favorites` - Get favorites
- `POST /api/favorites/{carId}` - Add favorite
- `DELETE /api/favorites/{carId}` - Remove favorite
- `GET /api/favorites/{carId}/check` - Check if favorite
- `GET /api/bookings?customerId={id}` - Get own bookings
- `GET /api/bookings/{id}` - Get own booking details
- `POST /api/bookings` - Create booking
- `GET /api/users/me` - Get profile
- `PUT /api/users/me` - Update profile

### Employee Endpoints (Requires JWT, Employee Role)
- `GET /api/bookings/employee?employeeId={id}` - Get assigned bookings
- `GET /api/bookings?employeeId={id}` - Get assigned bookings (alternative)
- `PATCH /api/bookings/{id}/status` - Update booking status
- `GET /api/users/me` - Get profile
- `PUT /api/users/me` - Update profile

### Manager Endpoints (Requires JWT, Manager Role)
- `GET /api/bookings` - Get all bookings (no filter required)
- `GET /api/bookings?customerId={id}` - Get customer bookings
- `GET /api/bookings?employeeId={id}` - Get employee bookings
- `GET /api/bookings/{id}` - Get any booking details
- `PATCH /api/bookings/{id}/status` - Update any booking status
- `GET /api/users/employees` - List all employees
- `POST /api/users/employees` - Create employee
- `PUT /api/users/employees/{id}` - Update employee
- `DELETE /api/users/employees/{id}` - Delete employee
- `POST /api/cars/{id}/image` - Upload car image
- `GET /api/users/me` - Get profile
- `PUT /api/users/me` - Update profile

---

## 🔄 Business Logic Flows

### Flow 1: Customer Creates Booking

```
1. Customer browses cars
   ↓
2. Customer selects car and views details
   ↓
3. Customer enters booking details:
   - Pickup date/time
   - Return date/time
   - Pickup location
   - Dropoff location
   ↓
4. System calculates:
   - Total days
   - Total price (days × daily_price)
   ↓
5. Customer submits booking
   ↓
6. System creates booking:
   - Status: "pending"
   - Customer: Logged-in user
   - Car: Selected car
   ↓
7. If status is "confirmed" or "active":
   - System finds employee with least bookings
   - Assigns employee to booking
   ↓
8. Booking saved to database
   ↓
9. Response returned to customer
```

### Flow 2: Employee Updates Booking Status

```
1. Employee views assigned bookings
   ↓
2. Employee selects booking
   ↓
3. Employee reviews booking details
   ↓
4. Employee updates status (e.g., "pending" → "confirmed")
   ↓
5. System checks:
   - If status is "confirmed" or "active"
   - AND no employee assigned
   ↓
6. System auto-assigns employee:
   - Finds employee with least bookings
   - Assigns to booking
   ↓
7. Booking updated in database
   ↓
8. Response returned to employee
```

### Flow 3: Manager Creates Employee

```
1. Manager navigates to Employee Management
   ↓
2. Manager fills employee form:
   - Name, Email, Password
   - Phone (optional)
   - Job Title
   - Hire Date
   ↓
3. Manager submits form
   ↓
4. System validates:
   - Email is unique
   - Required fields present
   ↓
5. System creates User:
   - Role: "employee"
   - Password: Hashed
   - isActive: true
   ↓
6. System creates Employee record:
   - Links to User via user_id
   - Sets job_title and hire_date
   ↓
7. Employee saved to database
   ↓
8. Response returned to manager
```

### Flow 4: Manager Deletes Employee

```
1. Manager selects employee to delete
   ↓
2. System checks if employee has assigned bookings
   ↓
3. If bookings exist:
   a. System finds all other employees
   b. Finds employee with least bookings
   c. Reassigns all bookings to that employee
   d. Deletes employee record
   e. Deletes user record
   ↓
4. If no bookings:
   - Deletes employee record
   - Deletes user record
   ↓
5. Response returned to manager
```

### Flow 5: Manager Uploads Car Image

```
1. Manager views car details
   ↓
2. Manager taps "Upload Image" button
   ↓
3. Manager selects image file
   ↓
4. System validates:
   - File is image (jpg, png, etc.)
   - File size ≤ 5MB
   - Manager role verified
   ↓
5. If old image exists:
   - Delete old image from Firebase Storage
   ↓
6. Upload new image to Firebase Storage
   ↓
7. Get public download URL
   ↓
8. Update car.imageUrl in database
   ↓
9. Response returned to manager
```

### Flow 6: Customer Adds Favorite

```
1. Customer browses cars
   ↓
2. Customer taps heart icon on car
   ↓
3. System checks:
   - User is authenticated
   - Car exists
   - Not already favorite
   ↓
4. System creates Favorite record:
   - user_id: Logged-in customer
   - car_id: Selected car
   ↓
5. Favorite saved to database
   ↓
6. Response returned to customer
   ↓
7. Heart icon updates to filled (red)
```

---

## 🔒 Security Rules

### Data Isolation

1. **Customers:**
   - Can only view their own bookings
   - Can only manage their own favorites
   - Cannot see other customers' data

2. **Employees:**
   - Can only view bookings assigned to them
   - Cannot view other employees' bookings
   - Cannot access customer management

3. **Managers:**
   - Can view all bookings
   - Can manage all employees
   - Can upload car images
   - Full system access

### Authorization Checks

- **JWT Token Required:** Most endpoints require valid JWT
- **Role Verification:** Backend checks role from JWT token
- **Data Filtering:** Queries filtered by user ID or role
- **Error Responses:**
  - `401 Unauthorized` - No token or invalid token
  - `403 Forbidden` - Valid token but insufficient permissions
  - `404 Not Found` - Resource doesn't exist

---

## 📱 Frontend Navigation by Role

### Customer Navigation (4 Tabs)
1. **Home** → Car List
2. **My Bookings** → Customer's bookings
3. **Favorites** → Favorite cars
4. **Profile** → User profile

### Employee Navigation (3 Tabs)
1. **Dashboard** → Assigned bookings
2. **Cars** → Car list (for reference)
3. **Profile** → User profile

### Manager Navigation (3 Tabs)
1. **Dashboard** → All bookings + Statistics
2. **Cars** → Car list + Image upload
3. **Profile** → User profile + Employee management

---

## 🎯 Key Features Summary

### Customer Features
✅ Browse and search cars  
✅ Add/remove favorites  
✅ Create bookings  
✅ View own bookings  
✅ Update profile  

### Employee Features
✅ View assigned bookings  
✅ Update booking status  
✅ Browse cars (reference)  
✅ Update profile  

### Manager Features
✅ View all bookings  
✅ Update any booking status  
✅ Manage employees (CRUD)  
✅ Upload car images  
✅ View statistics  
✅ Update profile  

---

## 🚀 Getting Started

### For Customers
1. Register account (`POST /api/auth/register`)
2. Login (`POST /api/auth/login`)
3. Browse cars
4. Create bookings
5. Manage favorites

### For Employees
1. Manager creates employee account
2. Employee logs in
3. View assigned bookings
4. Update booking statuses

### For Managers
1. Login with manager account
2. View dashboard (all bookings + stats)
3. Manage employees
4. Upload car images
5. Monitor system

---

**This system provides complete role-based access control with clear separation of duties for customers, employees, and managers! 🎉**
