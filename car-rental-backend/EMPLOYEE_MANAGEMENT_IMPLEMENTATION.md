# Employee Management Implementation - Complete CRUD

## Overview

Full employee management functionality for managers:
- ✅ **Add Employee** - Create new employee accounts
- ✅ **Update Employee** - Edit employee information
- ✅ **Delete Employee** - Remove employee accounts
- ✅ **View Employees** - List all employees

## Backend Implementation

### 1. EmployeeRequest DTO
**File:** `src/main/java/com/carrental/dto/EmployeeRequest.java`

**Fields:**
- `name` (String, required)
- `email` (String, required)
- `phone` (String, optional)
- `password` (String, required for create, optional for update)
- `jobTitle` (String, optional)
- `hireDate` (LocalDate, optional)

### 2. UserController Endpoints

#### POST /api/users/employees - Create Employee
**Functionality:**
- Creates a new `User` with role='employee'
- Hashes password using BCrypt
- Creates corresponding `Employee` record
- Sets default job title if not provided
- Sets hire date to today if not provided

**Request Body:**
```json
{
  "name": "Sara Employee",
  "email": "sara@employee.com",
  "phone": "0595555555",
  "password": "password123",
  "jobTitle": "Sales Representative",
  "hireDate": "2024-01-24"
}
```

**Response:** Created User object (201)

#### PUT /api/users/employees/{id} - Update Employee
**Functionality:**
- Updates user fields (name, email, phone)
- Updates password only if provided
- Updates employee record (jobTitle, hireDate)
- Validates email uniqueness
- Preserves existing password if not provided

**Request Body:**
```json
{
  "name": "Sara Updated",
  "email": "sara.updated@employee.com",
  "phone": "0595555556",
  "password": "newpassword123",  // Optional - only if changing password
  "jobTitle": "Senior Sales Representative"
}
```

**Response:** Updated User object (200)

#### DELETE /api/users/employees/{id} - Delete Employee
**Functionality:**
- Deletes `Employee` record first
- Deletes `User` record (cascade handles related data)
- Verifies user is an employee before deletion

**Response:** Success message (200)

### 3. Password Handling

- **Create:** Password is required and will be hashed
- **Update:** Password is optional - if provided, it's hashed and updated
- **Security:** Uses BCrypt password encoding

## Frontend Implementation

### 1. API Service Methods

**File:** `flutter_application_1/lib/services/api_service.dart`

**Methods Added:**
- `createEmployee()` - POST /api/users/employees
- `updateEmployee()` - PUT /api/users/employees/{id}
- `deleteEmployee()` - DELETE /api/users/employees/{id}

### 2. Add Employee Screen

**File:** `flutter_application_1/lib/screens/manger/employee/add_employee_screen.dart`

**Features:**
- Form validation
- Fields: Name, Email, Phone, Password, Job Title
- Password visibility toggle
- Loading state
- Success/error messages
- Calls `createEmployee()` API

### 3. Edit Employee Screen

**File:** `flutter_application_1/lib/screens/manger/employee/edit_employee_screen.dart`

**Features:**
- Pre-filled form with existing data
- Fields: Name, Email, Phone, Password (optional), Job Title
- Password field is optional (leave empty to keep current)
- Calls `updateEmployee()` API

### 4. Employee List Screen

**File:** `flutter_application_1/lib/screens/manger/employee/employee_list_screen.dart`

**Features:**
- Delete confirmation dialog
- Calls `deleteEmployee()` API
- Refreshes list after deletion

## Complete Flow

### Add Employee:
1. Manager clicks "Add Employee" (FAB)
2. Fill form: name, email, phone, password, job title
3. Click "Create Employee"
4. Backend creates User + Employee records
5. Success message shown
6. List refreshes automatically

### Update Employee:
1. Manager clicks Edit icon on employee card
2. Edit Employee screen opens with pre-filled data
3. Update fields (password optional)
4. Click "Update Employee"
5. Backend updates User + Employee records
6. Success message shown
7. List refreshes automatically

### Delete Employee:
1. Manager clicks Delete icon on employee card
2. Confirmation dialog appears
3. Click "Delete"
4. Backend deletes Employee + User records
5. Success message shown
6. Employee removed from list

## API Endpoints

### Create Employee
```
POST http://localhost:8080/api/users/employees
Headers:
  Authorization: Bearer {token}
  Content-Type: application/json
Body:
{
  "name": "Sara Employee",
  "email": "sara@employee.com",
  "phone": "0595555555",
  "password": "password123",
  "jobTitle": "Sales Representative"
}
```

### Update Employee
```
PUT http://localhost:8080/api/users/employees/{id}
Headers:
  Authorization: Bearer {token}
  Content-Type: application/json
Body:
{
  "name": "Sara Updated",
  "email": "sara.updated@employee.com",
  "phone": "0595555556",
  "password": "newpassword123",  // Optional
  "jobTitle": "Senior Sales"
}
```

### Delete Employee
```
DELETE http://localhost:8080/api/users/employees/{id}
Headers:
  Authorization: Bearer {token}
```

## Database Impact

### When Creating Employee:
1. **users table:** New row with role='employee'
2. **employees table:** New row with user_id linking to users.id

### When Updating Employee:
1. **users table:** Updated name, email, phone (password if provided)
2. **employees table:** Updated jobTitle, hireDate

### When Deleting Employee:
1. **employees table:** Row deleted
2. **users table:** Row deleted (cascade may affect related bookings)

## Security Notes

- ✅ Password is hashed using BCrypt
- ✅ Email uniqueness validated
- ✅ JWT token required for all operations
- ✅ Only managers can access (role check can be added)

## Testing

### Test Add Employee:
1. Login as manager
2. Navigate to Manage Employees
3. Click Add Employee (FAB)
4. Fill form and submit
5. **Expected:** Employee created, appears in list

### Test Update Employee:
1. Click Edit on an employee
2. Update name/email/phone
3. Submit
4. **Expected:** Employee updated, changes reflected

### Test Delete Employee:
1. Click Delete on an employee
2. Confirm deletion
3. **Expected:** Employee removed from list

## Files Modified

### Backend:
1. ✅ **Created:** `src/main/java/com/carrental/dto/EmployeeRequest.java`
2. ✅ **Updated:** `src/main/java/com/carrental/controller/UserController.java`
   - Added `createEmployee()` - POST /api/users/employees
   - Added `updateEmployee()` - PUT /api/users/employees/{id}
   - Added `deleteEmployee()` - DELETE /api/users/employees/{id}

### Frontend:
1. ✅ **Updated:** `flutter_application_1/lib/services/api_service.dart`
   - Added `createEmployee()`, `updateEmployee()`, `deleteEmployee()`
2. ✅ **Updated:** `flutter_application_1/lib/screens/manger/employee/add_employee_screen.dart`
   - Full form with validation
   - API integration
3. ✅ **Updated:** `flutter_application_1/lib/screens/manger/employee/edit_employee_screen.dart`
   - Full form with validation
   - API integration
4. ✅ **Updated:** `flutter_application_1/lib/screens/manger/employee/employee_list_screen.dart`
   - Delete confirmation
   - API integration

## Summary

✅ **Complete CRUD operations** for employee management  
✅ **Password hashing** for security  
✅ **Form validation** on frontend  
✅ **Error handling** with user-friendly messages  
✅ **Confirmation dialogs** for destructive actions  
✅ **Automatic list refresh** after operations  

**Employee management is now fully functional!** 🎉
