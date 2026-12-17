package com.hospital;

import java.sql.*;

public class DashboardDAO {
  public int countAppointments() throws SQLException {
    return count("SELECT COUNT(*) FROM appointments");
  }

  public int countBooked() throws SQLException {
    return count("SELECT COUNT(*) FROM appointments WHERE status='BOOKED'");
  }

  public int countCancelled() throws SQLException {
    return count("SELECT COUNT(*) FROM appointments WHERE status='CANCELLED'");
  }

  public int countDoctors() throws SQLException {
    return count("SELECT COUNT(*) FROM doctors");
  }

  private int count(String sql) throws SQLException {
    try (Connection c = DBConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql);
        ResultSet r = p.executeQuery()) {
      return r.next() ? r.getInt(1) : 0;
    }
  }
}
