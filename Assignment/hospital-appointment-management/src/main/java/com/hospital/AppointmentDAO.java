package com.hospital;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
  public void addAppointment(Appointment a) throws SQLException {
    String sql =
        "INSERT INTO appointments (patient_name, phone, doctor_name, appointment_date,"
            + " appointment_time, reason, status) VALUES (?, ?, ?, ?, ?, ?, 'BOOKED')";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      setFields(p, a);
      p.executeUpdate();
    }
  }

  public List<Appointment> getAllAppointments() throws SQLException {
    String sql =
        "SELECT * FROM appointments ORDER BY appointment_date DESC, appointment_time DESC,"
            + " appointment_id DESC";
    List<Appointment> list = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql);
        ResultSet r = p.executeQuery()) {
      while (r.next()) list.add(mapRow(r));
    }
    return list;
  }

  public List<Appointment> searchAppointments(String query) throws SQLException {
    String sql =
        "SELECT * FROM appointments WHERE CAST(appointment_id AS TEXT) = ? OR patient_name LIKE ?"
            + " ORDER BY appointment_date DESC, appointment_time DESC";
    List<Appointment> list = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, query.trim());
      p.setString(2, "%" + query.trim() + "%");
      try (ResultSet r = p.executeQuery()) {
        while (r.next()) list.add(mapRow(r));
      }
    }
    return list;
  }

  public boolean updateAppointment(Appointment a) throws SQLException {
    String sql =
        "UPDATE appointments SET patient_name=?, phone=?, doctor_name=?, appointment_date=?,"
            + " appointment_time=?, reason=? WHERE appointment_id=?";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      setFields(p, a);
      p.setInt(7, a.getAppointmentId());
      return p.executeUpdate() > 0;
    }
  }

  public boolean cancelAppointment(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement(
                "UPDATE appointments SET status='CANCELLED' WHERE appointment_id=?")) {
      p.setInt(1, id);
      return p.executeUpdate() > 0;
    }
  }

  public boolean deleteAppointment(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("DELETE FROM appointments WHERE appointment_id=?")) {
      p.setInt(1, id);
      return p.executeUpdate() > 0;
    }
  }

  private void setFields(PreparedStatement p, Appointment a) throws SQLException {
    p.setString(1, a.getPatientName());
    p.setString(2, a.getPhone());
    p.setString(3, a.getDoctorName());
    p.setString(4, a.getAppointmentDate());
    p.setString(5, a.getAppointmentTime());
    p.setString(6, a.getReason());
  }

  private Appointment mapRow(ResultSet r) throws SQLException {
    return new Appointment(
        r.getInt("appointment_id"),
        r.getString("patient_name"),
        r.getString("phone"),
        r.getString("doctor_name"),
        r.getString("appointment_date"),
        r.getString("appointment_time"),
        r.getString("reason"),
        r.getString("status"));
  }
}
