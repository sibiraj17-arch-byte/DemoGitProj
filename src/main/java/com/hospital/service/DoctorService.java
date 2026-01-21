package com.hospital.service;

import com.hospital.config.DatabaseConnection;
import java.sql.*;

public class DoctorService {
    
    public void displayAllDoctors() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT d.doctor_id, u.name, d.experience, d.specialization_id " +
                        "FROM doctor d " +
                        "INNER JOIN admin a ON d.admin_id = a.admin_id " +
                        "INNER JOIN users u ON a.user_id = u.user_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\n=== Available Doctors ===");
            System.out.printf("%-10s %-25s %-12s %-20s%n", 
                            "Doctor ID", "Name", "Experience", "Specialization");
            System.out.println("-------------------------------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-10d %-25s %-12d %-20s%n",
                    rs.getInt("doctor_id"),
                    rs.getString("name"),
                    rs.getInt("experience"),
                    getSpecializationName(rs.getInt("specialization_id")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void displayDoctorSchedule(int doctorId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT schedule_id, start_time, end_time, availability_status " +
                        "FROM schedule WHERE doctor_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\n=== Doctor Schedule ===");
            System.out.printf("%-12s %-12s %-12s %-20s%n", 
                            "Schedule ID", "Start Time", "End Time", "Status");
            System.out.println("-------------------------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-12d %-12s %-12s %-20s%n",
                    rs.getInt("schedule_id"),
                    rs.getTime("start_time"),
                    rs.getTime("end_time"),
                    rs.getString("availability_status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private String getSpecializationName(int specId) {
        switch(specId) {
            case 1: return "Cardiology";
            case 2: return "Neurology";
            case 3: return "Orthopedics";
            case 4: return "Pediatrics";
            case 5: return "General Medicine";
            default: return "General";
        }
    }
    
    public boolean addDoctor(String name, String email, String password, 
                            int experience, int specializationId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Insert into users table
            String userSql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, 'DOCTOR')";
            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, name);
            userStmt.setString(2, email);
            userStmt.setString(3, password);
            userStmt.executeUpdate();
            
            ResultSet rs = userStmt.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) {
                userId = rs.getInt(1);
            }
            
            // Insert into admin table (doctors need admin entry)
            String adminSql = "INSERT INTO admin (user_id) VALUES (?)";
            PreparedStatement adminStmt = conn.prepareStatement(adminSql, Statement.RETURN_GENERATED_KEYS);
            adminStmt.setInt(1, userId);
            adminStmt.executeUpdate();
            
            rs = adminStmt.getGeneratedKeys();
            int adminId = 0;
            if (rs.next()) {
                adminId = rs.getInt(1);
            }
            
            // Insert into doctor table
            String doctorSql = "INSERT INTO doctor (experience, specialization_id, admin_id) VALUES (?, ?, ?)";
            PreparedStatement doctorStmt = conn.prepareStatement(doctorSql);
            doctorStmt.setInt(1, experience);
            doctorStmt.setInt(2, specializationId);
            doctorStmt.setInt(3, adminId);
            doctorStmt.executeUpdate();
            
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }
}