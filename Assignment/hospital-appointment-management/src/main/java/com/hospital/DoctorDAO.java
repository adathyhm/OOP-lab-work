package com.hospital;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
  public void addDoctor(Doctor d) throws SQLException {
    String sql = "INSERT INTO doctors(name, specialization, phone, status) VALUES(?,?,?,?)";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      bind(p, d);
      p.executeUpdate();
    }
  }

  public boolean updateDoctor(Doctor d) throws SQLException {
    String sql = "UPDATE doctors SET name=?, specialization=?, phone=?, status=? WHERE doctor_id=?";
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      bind(p, d);
      p.setInt(5, d.getDoctorId());
      return p.executeUpdate() > 0;
    }
  }

  public boolean deleteDoctor(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement("DELETE FROM doctors WHERE doctor_id=?")) {
      p.setInt(1, id);
      return p.executeUpdate() > 0;
    }
  }

  public List<Doctor> getDoctors(String query) throws SQLException {
    String sql = "SELECT * FROM doctors WHERE name LIKE ? OR specialization LIKE ? ORDER BY name";
    List<Doctor> result = new ArrayList<>();
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      String q = "%" + query.trim() + "%";
      p.setString(1, q);
      p.setString(2, q);
      try (ResultSet r = p.executeQuery()) {
        while (r.next())
          result.add(
              new Doctor(
                  r.getInt("doctor_id"),
                  r.getString("name"),
                  r.getString("specialization"),
                  r.getString("phone"),
                  r.getString("status")));
      }
    }
    return result;
  }

  private void bind(PreparedStatement p, Doctor d) throws SQLException {
    p.setString(1, d.getName());
    p.setString(2, d.getSpecialization());
    p.setString(3, d.getPhone());
    p.setString(4, d.getStatus());
  }
}
