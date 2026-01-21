package com.hospital.model;

import java.sql.Date;

public class Appointment {
    private int appointmentId;
    private Date appointmentDate;
    private String purpose;
    private String status;
    private String type;
    private String paymentStatus;
    private int doctorId;
    private int patientId;
    private int scheduleId;
    public Appointment() {	
    }
    public Appointment(Date appointmentDate, String purpose, String status, 
                      String type, int doctorId, int patientId, int scheduleId) {
        this.appointmentDate = appointmentDate;
        this.purpose = purpose;
        this.status = status;
        this.type = type;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.scheduleId = scheduleId;
    }
    // Getters and Setters
    public int getAppointmentId() {
    	return appointmentId;
    	}
    public void setAppointmentId(int appointmentId) {
    	this.appointmentId = appointmentId;
    }
    public Date getAppointmentDate() {
    	return appointmentDate; 
    	}
    public void setAppointmentDate(Date appointmentDate) {
    	this.appointmentDate = appointmentDate;
    	}
    public String getPurpose() { 
    	return purpose; 
    	}
    public void setPurpose(String purpose) {
    	this.purpose = purpose; 
    	}
    public String getStatus() { 
    	return status; 
    	}
    public void setStatus(String status) { 
    	this.status = status; 
    	}
    public String getType() {
    	return type; 
    	}
    public void setType(String type) {
    	this.type = type;
    	}
    public String getPaymentStatus() { 
    	return paymentStatus;
    	}
    public void setPaymentStatus(String paymentStatus) { 
    	this.paymentStatus = paymentStatus; 
    	}
    public int getDoctorId() {
    	return doctorId; 
    	}
    public void setDoctorId(int doctorId) {
    	this.doctorId = doctorId; 
    	}
    public int getPatientId() { 
    	return patientId;
    	}
    public void setPatientId(int patientId) {
    	this.patientId = patientId; 
    	}
    public int getScheduleId() {
    	return scheduleId;
    	}
    public void setScheduleId(int scheduleId) { 
    	this.scheduleId = scheduleId; 
    	}
}