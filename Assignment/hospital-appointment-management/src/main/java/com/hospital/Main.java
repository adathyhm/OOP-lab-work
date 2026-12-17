package com.hospital;

import com.hospital.ui.AppointmentUI;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      new AppointmentUI().setVisible(true);
    });
  }
}
