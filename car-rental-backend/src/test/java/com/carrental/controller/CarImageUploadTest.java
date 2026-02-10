package com.carrental.controller;

import com.carrental.config.JwtUtil;
import com.carrental.entity.Car;
import com.carrental.entity.User;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import com.carrental.service.FirebaseStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for car image upload endpoint
 * Tests role-based access control for image uploads
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Car Image Upload Tests")
class CarImageUploadTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private FirebaseStorageService firebaseStorageService;

    private User customer;
    private User employee;
    private User manager;
    private Car testCar;
    private String customerToken;
    private String employeeToken;
    private String managerToken;

    @BeforeEach
    void setUp() {
        // Create test users
        customer = new User();
        customer.setName("Test Customer");
        customer.setEmail("testcustomer@test.com");
        customer.setPasswordHash(passwordEncoder.encode("password123"));
        customer.setRole(User.Role.customer);
        customer.setIsActive(true);
        customer = userRepository.save(customer);

        employee = new User();
        employee.setName("Test Employee");
        employee.setEmail("testemployee@test.com");
        employee.setPasswordHash(passwordEncoder.encode("password123"));
        employee.setRole(User.Role.employee);
        employee.setIsActive(true);
        employee = userRepository.save(employee);

        manager = new User();
        manager.setName("Test Manager");
        manager.setEmail("testmanager@test.com");
        manager.setPasswordHash(passwordEncoder.encode("password123"));
        manager.setRole(User.Role.manager);
        manager.setIsActive(true);
        manager = userRepository.save(manager);

        // Generate JWT tokens
        customerToken = "Bearer " + jwtUtil.generateToken(customer.getEmail(), customer.getRole().name(), customer.getId());
        employeeToken = "Bearer " + jwtUtil.generateToken(employee.getEmail(), employee.getRole().name(), employee.getId());
        managerToken = "Bearer " + jwtUtil.generateToken(manager.getEmail(), manager.getRole().name(), manager.getId());

        // Create test car
        testCar = new Car();
        testCar.setBrand("Toyota");
        testCar.setModel("Camry");
        testCar.setYear(2023);
        testCar.setType(Car.CarType.Sedan);
        testCar.setPlateNumber("TEST-123");
        testCar.setDailyPrice(new BigDecimal("50.00"));
        testCar.setStatus(Car.CarStatus.available);
        testCar = carRepository.save(testCar);
    }

    @Test
    @DisplayName("Manager can upload car image - 200 OK")
    void testManagerCanUploadImage() throws Exception {
        // Mock Firebase Storage service
        String mockImageUrl = "https://firebasestorage.googleapis.com/v0/b/test-bucket/o/cars/test-image.jpg?alt=media";
        when(firebaseStorageService.uploadImage(any(), eq("cars"))).thenReturn(mockImageUrl);

        // Create mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "test-image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        // Perform request
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(imageFile)
                        .header("Authorization", managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCar.getId()))
                .andExpect(jsonPath("$.imageUrl").value(mockImageUrl));
    }

    @Test
    @DisplayName("Customer cannot upload car image - 403 Forbidden")
    void testCustomerCannotUploadImage() throws Exception {
        // Create mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "test-image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        // Perform request
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(imageFile)
                        .header("Authorization", customerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Access denied. Only managers can upload car images."));
    }

    @Test
    @DisplayName("Employee cannot upload car image - 403 Forbidden")
    void testEmployeeCannotUploadImage() throws Exception {
        // Create mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "test-image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        // Perform request
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(imageFile)
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Access denied. Only managers can upload car images."));
    }

    @Test
    @DisplayName("Unauthenticated request - 401 Unauthorized")
    void testUnauthenticatedRequest() throws Exception {
        // Create mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "test-image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        // Perform request without token
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(imageFile))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Authentication required"));
    }

    @Test
    @DisplayName("Invalid file type - 400 Bad Request")
    void testInvalidFileType() throws Exception {
        // Create mock non-image file
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "test.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "not an image".getBytes()
        );

        // Perform request
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(textFile)
                        .header("Authorization", managerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File must be an image (jpg, png, etc.)"));
    }

    @Test
    @DisplayName("Empty file - 400 Bad Request")
    void testEmptyFile() throws Exception {
        // Create empty file
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[0]
        );

        // Perform request
        mockMvc.perform(multipart("/api/cars/{id}/image", testCar.getId())
                        .file(emptyFile)
                        .header("Authorization", managerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("File is required"));
    }

    @Test
    @DisplayName("Car not found - 404 Not Found")
    void testCarNotFound() throws Exception {
        // Create mock image file
        MockMultipartFile imageFile = new MockMultipartFile(
                "file",
                "test-image.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake image content".getBytes()
        );

        // Perform request with non-existent car ID
        mockMvc.perform(multipart("/api/cars/{id}/image", 99999L)
                        .file(imageFile)
                        .header("Authorization", managerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Car not found"));
    }
}
