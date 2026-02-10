# 🏗️ Car Rental System - Architecture Diagrams

## 📊 System Overview Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    FLUTTER FRONTEND                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │   Customer   │  │   Employee   │  │   Manager    │    │
│  │   Screens    │  │   Screens     │  │   Screens    │    │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘    │
│         │                 │                 │            │
│         └─────────────────┼─────────────────┘            │
│                           │                               │
│                  ┌────────▼─────────┐                     │
│                  │   ApiService     │                     │
│                  │  (HTTP Client)   │                     │
│                  └────────┬─────────┘                     │
└───────────────────────────┼───────────────────────────────┘
                             │
                             │ HTTP/REST API
                             │ JWT Authentication
                             │
┌───────────────────────────▼───────────────────────────────┐
│                 SPRING BOOT BACKEND                        │
│  ┌─────────────────────────────────────────────────────┐ │
│  │              CONTROLLER LAYER                        │ │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐         │ │
│  │  │   Auth   │ │ Booking   │ │   Car    │         │ │
│  │  │Controller│ │Controller │ │Controller│  ...    │ │
│  │  └────┬─────┘ └─────┬─────┘ └─────┬─────┘         │ │
│  └───────┼─────────────┼─────────────┼───────────────┘ │
│          │             │             │                  │
│  ┌───────▼─────────────▼─────────────▼───────────────┐ │
│  │              SERVICE LAYER                         │ │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐         │ │
│  │  │  Auth    │ │ Employee │ │ Firebase │         │ │
│  │  │ Service  │ │Assignment│ │ Storage  │         │ │
│  │  └────┬─────┘ └─────┬─────┘ └─────┬─────┘         │ │
│  └───────┼─────────────┼─────────────┼───────────────┘ │
│          │             │             │                  │
│  ┌───────▼─────────────▼─────────────▼───────────────┐ │
│  │           REPOSITORY LAYER                          │ │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐         │ │
│  │  │   User   │ │ Booking  │ │   Car    │         │ │
│  │  │Repository│ │Repository│ │Repository│  ...    │ │
│  │  └────┬─────┘ └─────┬─────┘ └─────┬─────┘         │ │
│  └───────┼─────────────┼─────────────┼───────────────┘ │
└──────────┼─────────────┼─────────────┼──────────────────┘
           │             │             │
           └─────────────┼─────────────┘
                         │
           ┌──────────────▼──────────────┐
           │      MYSQL DATABASE         │
           │  ┌──────────────────────┐  │
           │  │ users                │  │
           │  │ employees            │  │
           │  │ cars                 │  │
           │  │ bookings             │  │
           │  │ favorites            │  │
           │  │ locations            │  │
           │  └──────────────────────┘  │
           └─────────────────────────────┘
```

---

## 🔐 Authentication Flow Diagram

```
┌─────────────┐
│   User      │
│  (Frontend) │
└──────┬──────┘
       │
       │ 1. Enter email/password
       ▼
┌─────────────────────┐
│  Login Screen       │
│  (Flutter)          │
└──────┬──────────────┘
       │
       │ 2. POST /api/auth/login
       │    { email, password }
       ▼
┌─────────────────────┐
│  AuthController     │
│  (Backend)          │
└──────┬──────────────┘
       │
       │ 3. AuthService.login()
       ▼
┌─────────────────────┐
│  UserRepository     │
│  - Find by email    │
│  - Verify password  │
│  - Check isActive   │
└──────┬──────────────┘
       │
       │ 4. JwtUtil.generateToken()
       ▼
┌─────────────────────┐
│  JWT Token Created  │
│  Contains:          │
│  - userId           │
│  - email            │
│  - role             │
│  - expiration       │
└──────┬──────────────┘
       │
       │ 5. Return { token, user }
       ▼
┌─────────────────────┐
│  Frontend           │
│  - Save token       │
│  - Save user data   │
│  - Navigate to home │
└─────────────────────┘
```

---

## 🔄 API Request Flow Diagram

```
┌─────────────┐
│   Frontend  │
│  (Flutter)  │
└──────┬──────┘
       │
       │ 1. Prepare Request
       │    - Get token from storage
       │    - Add Authorization header
       │    - Build request body
       ▼
┌─────────────────────┐
│  HTTP Request       │
│  GET /api/bookings  │
│  Authorization:     │
│  Bearer {token}     │
└──────┬──────────────┘
       │
       │ 2. Network Call
       ▼
┌─────────────────────┐
│  Backend            │
│  BookingController  │
└──────┬──────────────┘
       │
       │ 3. Extract Token
       │    - Get Authorization header
       │    - Extract user ID
       │    - Extract role
       ▼
┌─────────────────────┐
│  JwtUtil            │
│  - Validate token   │
│  - Extract claims    │
└──────┬──────────────┘
       │
       │ 4. Check Authorization
       │    - Verify role
       │    - Check permissions
       ▼
┌─────────────────────┐
│  BookingRepository  │
│  - Query database    │
│  - Filter by role    │
└──────┬──────────────┘
       │
       │ 5. Process Data
       │    - Convert to DTOs
       │    - Apply business logic
       ▼
┌─────────────────────┐
│  Response           │
│  { bookings: [...] }│
└──────┬──────────────┘
       │
       │ 6. Return to Frontend
       ▼
┌─────────────────────┐
│  Frontend           │
│  - Parse JSON        │
│  - Update UI         │
└─────────────────────┘
```

---

## 🗄️ Database Relationships Diagram

```
┌─────────────┐
│    users    │
│  (id, name, │
│   email,    │
│   role)     │
└───┬─────┬───┘
    │     │
    │     │
    │     └──────────────────┐
    │                         │
    ▼                         ▼
┌──────────┐          ┌──────────────┐
│employees │          │  bookings   │
│(user_id) │          │(customer_id)│
└────┬─────┘          └───┬──────┬───┘
     │                    │      │
     │                    │      │
     │                    ▼      ▼
     │              ┌──────────┐ ┌──────────┐
     │              │   cars   │ │locations │
     │              └────┬─────┘ └──────────┘
     │                   │
     │                   │
     └───────────────────┼──────────┐
                         │          │
                         ▼          ▼
                   ┌──────────────┐
                   │  favorites   │
                   │(user_id,    │
                   │ car_id)     │
                   └──────────────┘
```

**Relationships:**
- `users` (1) ─── (1) `employees` (One-to-One)
- `users` (1) ─── (N) `bookings` (One-to-Many, as customer)
- `employees` (1) ─── (N) `bookings` (One-to-Many, as assigned employee)
- `cars` (1) ─── (N) `bookings` (One-to-Many)
- `users` (N) ─── (N) `cars` (Many-to-Many via `favorites`)
- `locations` (1) ─── (N) `bookings` (One-to-Many, as pickup/dropoff)

---

## 🔄 Booking Lifecycle Diagram

```
                    ┌─────────────┐
                    │   Customer   │
                    │ Creates      │
                    │ Booking      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │   pending   │
                    │ (no employee│
                    │  assigned)  │
                    └──────┬───────┘
                           │
                           │ Employee/Manager
                           │ Confirms
                           ▼
                    ┌─────────────┐
                    │  confirmed  │
                    │ (employee   │
                    │  auto-      │
                    │  assigned)  │
                    └──────┬───────┘
                           │
                           │ Status Update
                           │ to "active"
                           ▼
                    ┌─────────────┐
                    │   active    │
                    │ (car rented)│
                    └──────┬───────┘
                           │
                           │ Check Out
                           ▼
                    ┌─────────────┐
                    │  completed  │
                    │ (car        │
                    │  returned)  │
                    └─────────────┘

                    ┌─────────────┐
                    │  cancelled  │
                    │ (can happen │
                    │  at any time)│
                    └─────────────┘
```

---

## 👥 Role-Based Access Diagram

```
                    ┌─────────────┐
                    │   Request   │
                    │   Arrives   │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │ Extract JWT │
                    │   Token      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │ Get User ID │
                    │   & Role    │
                    └──────┬───────┘
                           │
                           ▼
            ┌──────────────┼──────────────┐
            │              │              │
            ▼              ▼              ▼
    ┌───────────┐  ┌───────────┐  ┌───────────┐
    │ CUSTOMER  │  │ EMPLOYEE  │  │ MANAGER   │
    └─────┬─────┘  └─────┬─────┘  └─────┬─────┘
          │              │              │
          ▼              ▼              ▼
    ┌───────────┐  ┌───────────┐  ┌───────────┐
    │ Own data  │  │ Assigned  │  │ All data  │
    │ only      │  │ bookings  │  │ access    │
    │           │  │ only      │  │           │
    └───────────┘  └───────────┘  └───────────┘
```

---

## 🔄 Auto-Assignment Flow Diagram

```
                    ┌─────────────┐
                    │ Status      │
                    │ Changes to  │
                    │ confirmed/  │
                    │ active      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │ Check:      │
                    │ assigned    │
                    │ employee    │
                    │ == null?    │
                    └──────┬───────┘
                           │
                    ┌──────┴──────┐
                    │             │
              YES   │             │ NO
                    │             │
                    ▼             ▼
        ┌───────────────┐   ┌─────────────┐
        │ Get All       │   │ Skip        │
        │ Employees     │   │ Assignment  │
        └───────┬───────┘   └─────────────┘
                │
                ▼
        ┌───────────────┐
        │ Count Bookings│
        │ Per Employee  │
        └───────┬───────┘
                │
                ▼
        ┌───────────────┐
        │ Find Employee │
        │ with Least     │
        │ Bookings       │
        └───────┬───────┘
                │
                ▼
        ┌───────────────┐
        │ Assign to     │
        │ Booking       │
        └───────┬───────┘
                │
                ▼
        ┌───────────────┐
        │ Save to       │
        │ Database      │
        └───────────────┘
```

---

## 📱 Frontend Navigation Flow

### Customer Navigation
```
Login
  ↓
Home (Cars List)
  ├─→ Car Details
  │     └─→ Create Booking
  │
  ├─→ My Bookings
  │     └─→ Booking Details
  │
  ├─→ Favorites
  │     └─→ Car Details
  │
  └─→ Profile
        └─→ Update Profile
```

### Employee Navigation
```
Login
  ↓
Dashboard (Assigned Bookings)
  ├─→ Booking Details
  │     └─→ Update Status
  │
  ├─→ Cars (Reference)
  │
  └─→ Profile
```

### Manager Navigation
```
Login
  ↓
Dashboard (All Bookings + Stats)
  ├─→ Booking Details
  │     └─→ Update Status
  │
  ├─→ Cars
  │     └─→ Upload Image
  │
  └─→ Profile
        └─→ Employee Management
              ├─→ Create Employee
              ├─→ Update Employee
              └─→ Delete Employee
```

---

## 🔐 Security Flow Diagram

```
                    ┌─────────────┐
                    │   Request   │
                    │   with JWT  │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │ Extract     │
                    │ Token from  │
                    │ Header      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌─────────────┐
                    │ Validate    │
                    │ Token       │
                    │ Signature   │
                    └──────┬───────┘
                           │
                    ┌──────┴──────┐
                    │             │
            Valid   │             │ Invalid
                    │             │
                    ▼             ▼
        ┌───────────────┐   ┌─────────────┐
        │ Check         │   │ Return 401  │
        │ Expiration    │   │ Unauthorized│
        └───────┬───────┘   └─────────────┘
                │
        ┌───────┴───────┐
        │               │
   Not Expired      Expired
        │               │
        ▼               ▼
┌───────────────┐  ┌─────────────┐
│ Extract       │  │ Return 401  │
│ User ID &     │  │ Token       │
│ Role          │  │ Expired     │
└───────┬───────┘  └─────────────┘
        │
        ▼
┌───────────────┐
│ Check Role    │
│ Permissions   │
└───────┬───────┘
        │
   ┌────┴────┐
   │         │
Authorized  Not Authorized
   │         │
   ▼         ▼
┌───────┐  ┌─────────────┐
│ Allow │  │ Return 403  │
│ Access│  │ Forbidden   │
└───────┘  └─────────────┘
```

---

## 🎯 Complete User Journey

### Customer Complete Journey
```
1. Register
   └─→ Account Created
        └─→ Auto-login

2. Browse Cars
   └─→ Search/Filter
        └─→ View Details
             └─→ Add to Favorites (Optional)
                  └─→ Create Booking
                       └─→ Booking Created (pending)

3. View My Bookings
   └─→ See Booking Status
        └─→ View Details
             └─→ Wait for Confirmation

4. Employee Confirms
   └─→ Status: confirmed
        └─→ Employee Assigned
             └─→ Customer Sees Update

5. Rental Period
   └─→ Status: active
        └─→ Customer Has Car

6. Return Car
   └─→ Employee Checks Out
        └─→ Status: completed
             └─→ Rental Ended
```

---

## 🔄 Data Synchronization

### How Data Stays Consistent

**Frontend:**
- Loads data on screen open
- Refreshes after actions
- Shows loading states
- Handles errors gracefully

**Backend:**
- Single source of truth (database)
- Transactions ensure consistency
- Foreign keys maintain relationships
- No caching (always fresh data)

**Example:**
```
1. Customer creates booking
   → Database updated immediately
   
2. Employee views dashboard
   → Queries database
   → Sees new booking
   
3. Employee confirms booking
   → Database updated
   → Status: confirmed
   → Employee assigned
   
4. Customer refreshes
   → Queries database
   → Sees updated status
```

---

## 🎯 Key Operating Principles

### 1. **Stateless Backend**
- No server-side sessions
- JWT tokens contain user info
- Each request is independent
- Scalable architecture

### 2. **Role-Based Security**
- Permissions based on role
- Data filtered by role
- Manual authorization checks
- Clear separation of access

### 3. **Automatic Workload Distribution**
- Auto-assignment on status change
- Least-bookings algorithm
- Fair employee distribution
- No manual assignment needed

### 4. **Data Isolation**
- Customers see only own data
- Employees see only assigned bookings
- Managers see everything
- Database queries filtered by role

### 5. **Clean Architecture**
- Controllers: HTTP handling
- Services: Business logic
- Repositories: Data access
- Entities: Database models

---

**These diagrams illustrate how your Car Rental System operates! 🚀**
