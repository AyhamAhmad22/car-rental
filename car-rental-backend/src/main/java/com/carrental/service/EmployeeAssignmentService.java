package com.carrental.service;

import com.carrental.entity.Booking;
import com.carrental.entity.Employee;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmployeeAssignmentService {
    private final EmployeeRepository employeeRepository;
    private final BookingRepository bookingRepository;

    /**
     * Assigns an employee to a booking using the least-bookings strategy.
     * If no employees exist, returns false.
     * 
     * @param booking The booking to assign an employee to
     * @return true if employee was assigned, false otherwise
     */
    @Transactional
    public boolean assignEmployeeToBooking(Booking booking) {
        // If booking already has an employee assigned, don't reassign
        if (booking.getAssignedEmployee() != null) {
            return true;
        }

        // Get all employees
        List<Employee> employees = employeeRepository.findAll();
        if (employees.isEmpty()) {
            System.out.println("EmployeeAssignmentService: No employees found in database");
            return false; // No employees available
        }

        System.out.println("EmployeeAssignmentService: Found " + employees.size() + " employees");

        // Find employee with least bookings assigned
        Employee selectedEmployee = findEmployeeWithLeastBookings(employees);

        if (selectedEmployee != null) {
            booking.setAssignedEmployee(selectedEmployee);
            System.out.println("EmployeeAssignmentService: Assigned employee " + selectedEmployee.getUserId() + " to booking " + booking.getId());
            return true;
        }

        System.out.println("EmployeeAssignmentService: Failed to select employee");
        return false;
    }

    /**
     * Finds the employee with the least number of assigned bookings.
     * If multiple employees have the same count, returns the first one.
     * 
     * @param employees List of all employees
     * @return Employee with least bookings, or null if list is empty
     */
    private Employee findEmployeeWithLeastBookings(List<Employee> employees) {
        if (employees.isEmpty()) {
            return null;
        }

        Employee selectedEmployee = employees.get(0);
        long minBookings = countBookingsForEmployee(selectedEmployee);

        for (Employee employee : employees) {
            long bookingCount = countBookingsForEmployee(employee);
            if (bookingCount < minBookings) {
                minBookings = bookingCount;
                selectedEmployee = employee;
            }
        }

        return selectedEmployee;
    }

    /**
     * Counts the number of bookings assigned to an employee.
     * 
     * @param employee The employee to count bookings for
     * @return Number of bookings assigned to this employee
     */
    private long countBookingsForEmployee(Employee employee) {
        return bookingRepository.findByAssignedEmployee_UserId(employee.getUserId()).size();
    }

    /**
     * Checks if there are any employees in the system.
     * 
     * @return true if employees exist, false otherwise
     */
    public boolean hasEmployees() {
        return employeeRepository.count() > 0;
    }
}
