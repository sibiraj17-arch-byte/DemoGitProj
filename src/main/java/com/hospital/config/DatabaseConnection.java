package com.hospital.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "hospital_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // Change this to your MySQL password
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL + DB_NAME, USER, PASSWORD);
    }
    
    public static void initializeDatabase() {
        try {
            // Connect without database name
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement stmt = conn.createStatement();
            
            // Create database if not exists
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            System.out.println("Database created or already exists.");
            
            conn.close();
            
            // Connect to the database
            conn = getConnection();
            stmt = conn.createStatement();
            
            // Drop tables if they exist (in reverse order of dependencies)
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
            stmt.executeUpdate("DROP TABLE IF EXISTS prescription_medicine");
            stmt.executeUpdate("DROP TABLE IF EXISTS medicine");
            stmt.executeUpdate("DROP TABLE IF EXISTS prescription");
            stmt.executeUpdate("DROP TABLE IF EXISTS payment");
            stmt.executeUpdate("DROP TABLE IF EXISTS appointment");
            stmt.executeUpdate("DROP TABLE IF EXISTS appointment_check");
            stmt.executeUpdate("DROP TABLE IF EXISTS schedule");
            stmt.executeUpdate("DROP TABLE IF EXISTS doctor");
            stmt.executeUpdate("DROP TABLE IF EXISTS patient");
            stmt.executeUpdate("DROP TABLE IF EXISTS admin");
            stmt.executeUpdate("DROP TABLE IF EXISTS users");
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
            
            // 1. Create Users table (Base table)
            String createUsersTable = "CREATE TABLE users (" +
                    "user_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'DOCTOR', 'PATIENT')))";
            stmt.executeUpdate(createUsersTable);
            System.out.println("✓ Users table created");
            
            // 2. Create Admin table (1:1 with Users)
            String createAdminTable = "CREATE TABLE admin (" +
                    "admin_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "user_id INT NOT NULL UNIQUE, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)";
            stmt.executeUpdate(createAdminTable);
            System.out.println("✓ Admin table created");
            
            // 3. Create Doctor table (manages relationship)
            String createDoctorTable = "CREATE TABLE doctor (" +
                    "doctor_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "experience INT, " +
                    "specialization_id INT, " +
                    "admin_id INT, " +
                    "FOREIGN KEY (admin_id) REFERENCES admin(admin_id) ON DELETE SET NULL)";
            stmt.executeUpdate(createDoctorTable);
            System.out.println("✓ Doctor table created");
            
            // 4. Create Patient table (1:1 with Users)
            String createPatientTable = "CREATE TABLE patient (" +
                    "patient_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "user_id INT NOT NULL UNIQUE, " +
                    "phone VARCHAR(15), " +
                    "address VARCHAR(255), " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE)";
            stmt.executeUpdate(createPatientTable);
            System.out.println("✓ Patient table created");
            
            // 5. Create Schedule table (1:N with Doctor)
            String createScheduleTable = "CREATE TABLE schedule (" +
                    "schedule_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "doctor_id INT NOT NULL, " +
                    "start_time TIME NOT NULL, " +
                    "end_time TIME NOT NULL, " +
                    "availability_status VARCHAR(20) DEFAULT 'Available', " +
                    "FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id) ON DELETE CASCADE)";
            stmt.executeUpdate(createScheduleTable);
            System.out.println("✓ Schedule table created");
            
            // 6. Create Appointment_Check table (for checks/specialization)
            String createAppointmentCheckTable = "CREATE TABLE appointment_check (" +
                    "check_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "specialization_name VARCHAR(100), " +
                    "description TEXT)";
            stmt.executeUpdate(createAppointmentCheckTable);
            System.out.println("✓ Appointment_Check table created");
            
            // 7. Create Appointment table (central table with multiple relationships)
            String createAppointmentTable = "CREATE TABLE appointment (" +
                    "appointment_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "appointment_date DATE NOT NULL, " +
                    "purpose VARCHAR(255), " +
                    "status VARCHAR(20) DEFAULT 'PENDING', " +
                    "type VARCHAR(20), " +
                    "payment_status VARCHAR(20) DEFAULT 'PENDING', " +
                    "doctor_id INT NOT NULL, " +
                    "patient_id INT NOT NULL, " +
                    "schedule_id INT NOT NULL, " +
                    "check_id INT, " +
                    "FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (patient_id) REFERENCES patient(patient_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (schedule_id) REFERENCES schedule(schedule_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (check_id) REFERENCES appointment_check(check_id) ON DELETE SET NULL)";
            stmt.executeUpdate(createAppointmentTable);
            System.out.println("✓ Appointment table created");
            
            // 8. Create Prescription table (1:N with Patient, linked to Appointment)
            String createPrescriptionTable = "CREATE TABLE prescription (" +
                    "prescription_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "patient_id INT NOT NULL, " +
                    "doctor_id INT, " +
                    "diagnosis VARCHAR(255), " +
                    "summary TEXT, " +
                    "date_of_issue DATE DEFAULT (CURRENT_DATE), " +
                    "appointment_id INT, " +
                    "FOREIGN KEY (patient_id) REFERENCES patient(patient_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id) ON DELETE SET NULL, " +
                    "FOREIGN KEY (appointment_id) REFERENCES appointment(appointment_id) ON DELETE SET NULL)";
            stmt.executeUpdate(createPrescriptionTable);
            System.out.println("✓ Prescription table created");
            
            // 9. Create Medicine table
            String createMedicineTable = "CREATE TABLE medicine (" +
                    "medicine_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "medicine_name VARCHAR(100) NOT NULL, " +
                    "dosage_form VARCHAR(50), " +
                    "dosage_strength VARCHAR(50), " +
                    "quantity INT DEFAULT 0)";
            stmt.executeUpdate(createMedicineTable);
            System.out.println("✓ Medicine table created");
            
            // 10. Create Prescription_Medicine junction table (M:N relationship)
            String createPrescriptionMedicineTable = "CREATE TABLE prescription_medicine (" +
                    "prescription_medicine_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "prescription_id INT NOT NULL, " +
                    "medicine_id INT NOT NULL, " +
                    "dosage VARCHAR(100), " +
                    "frequency VARCHAR(50), " +
                    "duration VARCHAR(50), " +
                    "FOREIGN KEY (prescription_id) REFERENCES prescription(prescription_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (medicine_id) REFERENCES medicine(medicine_id) ON DELETE CASCADE)";
            stmt.executeUpdate(createPrescriptionMedicineTable);
            System.out.println("✓ Prescription_Medicine table created");
            
            // 11. Create Payment table (1:1 with Appointment)
            String createPaymentTable = "CREATE TABLE payment (" +
                    "payment_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "appointment_id INT NOT NULL, " +
                    "amount DECIMAL(10,2) NOT NULL, " +
                    "method VARCHAR(50), " +
                    "payment_date DATE DEFAULT (CURRENT_DATE), " +
                    "FOREIGN KEY (appointment_id) REFERENCES appointment(appointment_id) ON DELETE CASCADE)";
            stmt.executeUpdate(createPaymentTable);
            System.out.println("✓ Payment table created");
            
            // Create indexes for performance
            stmt.executeUpdate("CREATE INDEX idx_user_email ON users(email)");
            stmt.executeUpdate("CREATE INDEX idx_appointment_date ON appointment(appointment_date)");
            stmt.executeUpdate("CREATE INDEX idx_appointment_patient ON appointment(patient_id)");
            stmt.executeUpdate("CREATE INDEX idx_appointment_doctor ON appointment(doctor_id)");
            System.out.println("✓ Indexes created");
            
            System.out.println("\n========================================");
            System.out.println("All tables created successfully!");
            System.out.println("========================================\n");
            
            stmt.close();
            conn.close();
            
        } catch (SQLException e) {
            System.err.println("Error initializing database:");
            e.printStackTrace();
        }
    }
}