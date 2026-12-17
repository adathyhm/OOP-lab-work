package com.hospital;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {
  private static final String URL = "jdbc:sqlite:appointments.db";

  private DBConnection() {}

  public static Connection getConnection() throws SQLException {
    Connection connection = DriverManager.getConnection(URL);
    try (Statement statement = connection.createStatement()) {
      statement.execute("PRAGMA foreign_keys = ON");
      statement.execute("PRAGMA busy_timeout = 5000");
    }
    return connection;
  }

  public static void initializeDatabase() throws SQLException {
    String sql =
        """
        CREATE TABLE IF NOT EXISTS appointments (
            appointment_id INTEGER PRIMARY KEY AUTOINCREMENT,
            patient_name TEXT NOT NULL,
            phone TEXT NOT NULL,
            doctor_name TEXT NOT NULL,
            appointment_date TEXT NOT NULL,
            appointment_time TEXT NOT NULL,
            reason TEXT NOT NULL,
            status TEXT NOT NULL DEFAULT 'BOOKED'
                CHECK (status IN ('BOOKED', 'CANCELLED'))
        )
        """;
    try (Connection connection = getConnection();
        Statement statement = connection.createStatement()) {
      statement.execute(sql);
      statement.execute(
          """
          CREATE TABLE IF NOT EXISTS doctors (
              doctor_id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              specialization TEXT NOT NULL,
              phone TEXT NOT NULL,
              status TEXT NOT NULL DEFAULT 'AVAILABLE'
                  CHECK (status IN ('AVAILABLE', 'UNAVAILABLE'))
          )
          """);
    }
  }
}
