package com.hospital;

public class Doctor {
  private final int doctorId;
  private final String name;
  private final String specialization;
  private final String phone;
  private final String status;

  public Doctor(int doctorId, String name, String specialization, String phone, String status) {
    this.doctorId = doctorId;
    this.name = name;
    this.specialization = specialization;
    this.phone = phone;
    this.status = status;
  }

  public int getDoctorId() {
    return doctorId;
  }

  public String getName() {
    return name;
  }

  public String getSpecialization() {
    return specialization;
  }

  public String getPhone() {
    return phone;
  }

  public String getStatus() {
    return status;
  }
}
