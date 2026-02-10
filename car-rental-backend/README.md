# Car Rental Backend API

Spring Boot backend for the Car Rental application.

## Setup Instructions

1. **Prerequisites**
   - Java 17 or higher
   - Maven 3.6+
   - MySQL 8.0+

2. **Database Setup**
   - Create MySQL database: `car_rental_db`
   - Update `application.properties` with your database credentials:
     ```properties
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **API Endpoints**
   - Base URL: `http://localhost:8080/api`
   - Auth: `/api/auth/login`, `/api/auth/register`
   - Cars: `/api/cars`
   - Bookings: `/api/bookings`
   - Payments: `/api/payments`
   - Locations: `/api/locations`
   - Users: `/api/users/me`
   - Notifications: `/api/notifications`

## Configuration

Update `application.properties`:
- Database connection details
- JWT secret key (change in production!)
- Server port (default: 8080)

## Security

- JWT-based authentication
- Password encryption using BCrypt
- CORS enabled for Flutter app
