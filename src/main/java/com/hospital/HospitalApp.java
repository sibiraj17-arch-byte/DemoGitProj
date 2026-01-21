package com.hospital;

import com.hospital.config.DatabaseConnection;
import com.hospital.model.Appointment;
import com.hospital.model.User;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.UserService;

import java.sql.Date;
import java.util.Scanner;

public class HospitalApp {
    private static Scanner scanner = new Scanner(System.in);
    private static UserService userService = new UserService();
    private static DoctorService doctorService = new DoctorService();
    private static AppointmentService appointmentService = new AppointmentService();
    private static User currentUser = null;
    private static int currentPatientId = -1;
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("Doctor Online Appointment Booking System");
        System.out.println("===========================================\n");
        
        // Initialize database
        DatabaseConnection.initializeDatabase();
        
        while (true) {
            if (currentUser == null) {
                showMainMenu();
            } else {
                if ("PATIENT".equals(currentUser.getRole())) {
                    showPatientMenu();
                } else if ("ADMIN".equals(currentUser.getRole())) {
                    showAdminMenu();
                } else {
                    showMainMenu();
                }
            }
        }
    }
    
    private static void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register as Patient");
        System.out.println("3. Browse Doctors (Guest)");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                registerPatient();
                break;
            case 3:
                doctorService.displayAllDoctors();
                break;
            case 4:
                System.out.println("Thank you for using Hospital Management System!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private static void login() {
        System.out.print("\nEnter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        currentUser = userService.login(email, password);
        if (currentUser != null) {
            System.out.println("\nLogin successful! Welcome, " + currentUser.getName());
            if ("PATIENT".equals(currentUser.getRole())) {
                currentPatientId = userService.getPatientId(currentUser.getUserId());
            }
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }
    
    private static void registerPatient() {
        System.out.println("\n=== Patient Registration ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter address: ");
        String address = scanner.nextLine();
        
        if (userService.registerPatient(name, email, password, phone, address)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Email might already exist.");
        }
    }
    
    private static void showPatientMenu() {
        System.out.println("\n=== Patient Menu ===");
        System.out.println("1. View All Doctors");
        System.out.println("2. Book Appointment");
        System.out.println("3. View My Appointments");
        System.out.println("4. Cancel Appointment");
        System.out.println("5. Reschedule Appointment");
        System.out.println("6. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                doctorService.displayAllDoctors();
                break;
            case 2:
                bookAppointment();
                break;
            case 3:
                appointmentService.viewPatientAppointments(currentPatientId);
                break;
            case 4:
                cancelAppointment();
                break;
            case 5:
                rescheduleAppointment();
                break;
            case 6:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private static void showAdminMenu() {
        System.out.println("\n=== Admin Menu ===");
        System.out.println("1. View All Appointments");
        System.out.println("2. View All Doctors");
        System.out.println("3. Add New Doctor");
        System.out.println("4. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                appointmentService.viewAllAppointments();
                break;
            case 2:
                doctorService.displayAllDoctors();
                break;
            case 3:
                addDoctor();
                break;
            case 4:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    
    private static void bookAppointment() {
        doctorService.displayAllDoctors();
        
        System.out.print("\nEnter Doctor ID: ");
        int doctorId = getIntInput();
        
        doctorService.displayDoctorSchedule(doctorId);
        
        System.out.print("\nEnter Schedule ID: ");
        int scheduleId = getIntInput();
        
        System.out.print("Enter appointment date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        
        System.out.print("Enter purpose of visit: ");
        String purpose = scanner.nextLine();
        
        System.out.print("Enter appointment type (IN-CLINIC/VIDEO): ");
        String type = scanner.nextLine().toUpperCase();
        
        try {
            Date appointmentDate = Date.valueOf(dateStr);
            Appointment appointment = new Appointment(
                appointmentDate, purpose, "PENDING", type, 
                doctorId, currentPatientId, scheduleId
            );
            
            if (appointmentService.bookAppointment(appointment)) {
                System.out.println("Appointment booked successfully!");
            } else {
                System.out.println("Failed to book appointment.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD format.");
        }
    }
    
    private static void cancelAppointment() {
        appointmentService.viewPatientAppointments(currentPatientId);
        
        System.out.print("\nEnter Appointment ID to cancel: ");
        int appointmentId = getIntInput();
        
        if (appointmentService.cancelAppointment(appointmentId, currentPatientId)) {
            System.out.println("Appointment cancelled successfully!");
        } else {
            System.out.println("Failed to cancel appointment. It may not exist or already be completed/cancelled.");
        }
    }
    
    private static void rescheduleAppointment() {
        appointmentService.viewPatientAppointments(currentPatientId);
        
        System.out.print("\nEnter Appointment ID to reschedule: ");
        int appointmentId = getIntInput();
        
        System.out.print("Enter new date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        
        System.out.print("Enter new Schedule ID: ");
        int scheduleId = getIntInput();
        
        try {
            Date newDate = Date.valueOf(dateStr);
            if (appointmentService.rescheduleAppointment(appointmentId, currentPatientId, newDate, scheduleId)) {
                System.out.println("Appointment rescheduled successfully!");
            } else {
                System.out.println("Failed to reschedule appointment.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD format.");
        }
    }
    
    private static void addDoctor() {
        System.out.println("\n=== Add New Doctor ===");
        System.out.print("Enter doctor name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter years of experience: ");
        int experience = getIntInput();
        
        System.out.println("\nSpecializations:");
        System.out.println("1. Cardiology");
        System.out.println("2. Neurology");
        System.out.println("3. Orthopedics");
        System.out.println("4. Pediatrics");
        System.out.println("5. General Medicine");
        System.out.print("Enter specialization ID: ");
        int specializationId = getIntInput();
        
        if (doctorService.addDoctor(name, email, password, experience, specializationId)) {
            System.out.println("Doctor added successfully!");
        } else {
            System.out.println("Failed to add doctor.");
        }
    }
    
    private static void logout() {
        currentUser = null;
        currentPatientId = -1;
        System.out.println("Logged out successfully!");
    }
    
    private static int getIntInput() {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}