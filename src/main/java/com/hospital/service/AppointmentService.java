package com.hospital.service;

import com.hospital.config.DatabaseConnection;
import com.hospital.model.Appointment;
import java.sql.*;

public class AppointmentService {
    
    public boolean bookAppointment(Appointment appointment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO appointment (appointment_date, purpose, status, type, " +
                        "payment_status, doctor_id, patient_id, schedule_id) " +
                        "VALUES (?, ?, ?, ?, 'PENDING', ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, appointment.getAppointmentDate());
            pstmt.setString(2, appointment.getPurpose());
            pstmt.setString(3, "PENDING");
            pstmt.setString(4, appointment.getType());
            pstmt.setInt(5, appointment.getDoctorId());
            pstmt.setInt(6, appointment.getPatientId());
            pstmt.setInt(7, appointment.getScheduleId());
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public void viewPatientAppointments(int patientId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT a.appointment_id, a.appointment_date, u.name as doctor_name, " +
                        "a.purpose, a.status, a.type, a.payment_status " +
                        "FROM appointment a " +
                        "INNER JOIN doctor d ON a.doctor_id = d.doctor_id " +
                        "INNER JOIN admin ad ON d.admin_id = ad.admin_id " +
                        "INNER JOIN users u ON ad.user_id = u.user_id " +
                        "WHERE a.patient_id = ? " +
                        "ORDER BY a.appointment_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\n=== Your Appointments ===");
            System.out.printf("%-5s %-12s %-20s %-20s %-10s %-10s %-15s%n",
                            "ID", "Date", "Doctor", "Purpose", "Status", "Type", "Payment");
            System.out.println("----------------------------------------------------------------------------------------");
            
            boolean hasAppointments = false;
            while (rs.next()) {
                hasAppointments = true;
                System.out.printf("%-5d %-12s %-20s %-20s %-10s %-10s %-15s%n",
                    rs.getInt("appointment_id"),
                    rs.getDate("appointment_date"),
                    rs.getString("doctor_name"),
                    rs.getString("purpose"),
                    rs.getString("status"),
                    rs.getString("type"),
                    rs.getString("payment_status"));
            }
            
            if (!hasAppointments) {
                System.out.println("No appointments found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean cancelAppointment(int appointmentId, int patientId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE appointment SET status = 'CANCELLED' " +
                        "WHERE appointment_id = ? AND patient_id = ? AND status = 'PENDING'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, appointmentId);
            pstmt.setInt(2, patientId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean rescheduleAppointment(int appointmentId, int patientId, 
                                        Date newDate, int newScheduleId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE appointment SET appointment_date = ?, schedule_id = ? " +
                        "WHERE appointment_id = ? AND patient_id = ? AND status = 'PENDING'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, newDate);
            pstmt.setInt(2, newScheduleId);
            pstmt.setInt(3, appointmentId);
            pstmt.setInt(4, patientId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public void viewAllAppointments() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT a.appointment_id, a.appointment_date, " +
                        "u1.name as patient_name, u2.name as doctor_name, " +
                        "a.purpose, a.status, a.type " +
                        "FROM appointment a " +
                        "INNER JOIN patient p ON a.patient_id = p.patient_id " +
                        "INNER JOIN users u1 ON p.user_id = u1.user_id " +
                        "INNER JOIN doctor d ON a.doctor_id = d.doctor_id " +
                        "INNER JOIN admin ad ON d.admin_id = ad.admin_id " +
                        "INNER JOIN users u2 ON ad.user_id = u2.user_id " +
                        "ORDER BY a.appointment_date DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\n=== All Appointments ===");
            System.out.printf("%-5s %-12s %-20s %-20s %-20s %-10s %-10s%n",
                            "ID", "Date", "Patient", "Doctor", "Purpose", "Status", "Type");
            System.out.println("----------------------------------------------------------------------------------------------");
            
            while (rs.next()) {
                System.out.printf("%-5d %-12s %-20s %-20s %-20s %-10s %-10s%n",
                    rs.getInt("appointment_id"),
                    rs.getDate("appointment_date"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getString("purpose"),
                    rs.getString("status"),
                    rs.getString("type"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}