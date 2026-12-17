package com.hospital;

public class Appointment {
  private int appointmentId;
  private String patientName;
  private String phone;
  private String doctorName;
  private String appointmentDate;
  private String appointmentTime;
  private String reason;
  private String status;

  public Appointment(
      int appointmentId,
      String patientName,
      String phone,
      String doctorName,
      String appointmentDate,
      String appointmentTime,
      String reason,
      String status) {
    this.appointmentId = appointmentId;
    this.patientName = patientName;
    this.phone = phone;
    this.doctorName = doctorName;
    this.appointmentDate = appointmentDate;
    this.appointmentTime = appointmentTime;
    this.reason = reason;
    this.status = status;
  }

  public int getAppointmentId() {
    return appointmentId;
  }

  public String getPatientName() {
    return patientName;
  }

  public String getPhone() {
    return phone;
  }

  public String getDoctorName() {
    return doctorName;
  }

  public String getAppointmentDate() {
    return appointmentDate;
  }

  public String getAppointmentTime() {
    return appointmentTime;
  }

  public String getReason() {
    return reason;
  }

  public String getStatus() {
    return status;
  }
}
