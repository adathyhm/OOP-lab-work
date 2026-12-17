package com.hospital.ui;

import com.hospital.Appointment;
import com.hospital.AppointmentDAO;
import com.hospital.Doctor;
import com.hospital.DoctorDAO;
import com.hospital.DashboardDAO;
import com.hospital.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentUI extends JFrame {
    private final AppointmentDAO dao = new AppointmentDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final DefaultTableModel doctorModel = new DefaultTableModel(
        new String[]{"ID", "Name", "Specialization", "Phone", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable doctorTable = new JTable(doctorModel);
    private int selectedDoctorId = -1;
    private JLabel totalValue, bookedValue, cancelledValue, doctorsValue;
    private final JTextField patient = new JTextField(17);
    private final JTextField phone = new JTextField(17);
    private final JTextField doctor = new JTextField(17);
    private final JTextField date = new JTextField(17);
    private final JTextField time = new JTextField(17);
    private final JTextArea reason = new JTextArea(3, 17);
    private final JTextField search = new JTextField(16);
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Patient", "Phone", "Doctor", "Date", "Time", "Reason", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public AppointmentUI() {
        setTitle("Hospital Appointment Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        buildUI();
        try {
            DBConnection.initializeDatabase();
            loadAll();
        } catch (SQLException ex) {
            error("Database initialization failed: " + ex.getMessage());
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.setBackground(new Color(245, 248, 252));
        setContentPane(root);

        JLabel heading = new JLabel("Hospital Appointment Management");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(new Color(28, 67, 105));
        root.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", buildDashboard());
        JPanel appointments = new JPanel(new BorderLayout());
        appointments.setOpaque(false);
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        content.add(buildForm(), BorderLayout.WEST);
        content.add(buildRecords(), BorderLayout.CENTER);
        appointments.add(content, BorderLayout.CENTER);
        appointments.setBorder(new EmptyBorder(10, 0, 0, 0));
        tabs.addTab("Appointments", appointments);
        tabs.addTab("Doctors", buildDoctorsPanel());
        root.add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout(12, 18));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 4, 4, 4));
        JLabel intro = new JLabel("Overview of your hospital appointments");
        intro.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panel.add(intro, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);
        totalValue = addDashboardCard(cards, "Total appointments", new Color(42, 91, 145));
        bookedValue = addDashboardCard(cards, "Booked appointments", new Color(35, 135, 93));
        cancelledValue = addDashboardCard(cards, "Cancelled appointments", new Color(190, 82, 75));
        doctorsValue = addDashboardCard(cards, "Registered doctors", new Color(117, 83, 155));
        panel.add(cards, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh dashboard");
        refresh.addActionListener(e -> refreshDashboard());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refresh);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel addDashboardCard(JPanel parent, String title, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
            new EmptyBorder(18, 16, 18, 16)));
        JLabel heading = new JLabel(title);
        heading.setForeground(new Color(85, 95, 110));
        JLabel value = new JLabel("—");
        value.setFont(new Font("SansSerif", Font.BOLD, 30));
        value.setForeground(accent);
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        parent.add(card);
        return value;
    }

    private JPanel buildDoctorsPanel() {
        JPanel outer = new JPanel(new BorderLayout(12, 12));
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(12, 4, 4, 4));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Doctor Details"));
        form.setPreferredSize(new Dimension(300, 0));
        JTextField name = new JTextField(16);
        JTextField specialty = new JTextField(16);
        JTextField phoneField = new JTextField(16);
        JComboBox<String> status = new JComboBox<>(new String[]{"AVAILABLE", "UNAVAILABLE"});
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 8, 7, 8);
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.gridx = 0;
        String[] labels = {"Doctor name", "Specialization", "Phone number", "Availability"};
        JComponent[] fields = {name, specialty, phoneField, status};
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i * 2; form.add(new JLabel(labels[i]), g);
            g.gridy = i * 2 + 1; form.add(fields[i], g);
        }
        JPanel actions = new JPanel(new GridLayout(0, 2, 6, 6));
        actions.setOpaque(false);
        JButton add = new JButton("Add"); JButton update = new JButton("Update");
        JButton delete = new JButton("Delete"); JButton clear = new JButton("Clear");
        actions.add(add); actions.add(update); actions.add(delete); actions.add(clear);
        g.gridy = 8; g.weighty = 1; g.anchor = GridBagConstraints.NORTH;
        form.add(actions, g);

        JPanel records = new JPanel(new BorderLayout(8, 8));
        records.setBackground(Color.WHITE);
        records.setBorder(BorderFactory.createTitledBorder("Doctor Directory"));
        JTextField find = new JTextField(18);
        JButton searchButton = new JButton("Search");
        JButton showAll = new JButton("Show All");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search name/specialization:"));
        searchBar.add(find); searchBar.add(searchButton); searchBar.add(showAll);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.setRowHeight(25);
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && doctorTable.getSelectedRow() >= 0) {
                int row = doctorTable.convertRowIndexToModel(doctorTable.getSelectedRow());
                selectedDoctorId = (int) doctorModel.getValueAt(row, 0);
                name.setText(String.valueOf(doctorModel.getValueAt(row, 1)));
                specialty.setText(String.valueOf(doctorModel.getValueAt(row, 2)));
                phoneField.setText(String.valueOf(doctorModel.getValueAt(row, 3)));
                status.setSelectedItem(String.valueOf(doctorModel.getValueAt(row, 4)));
            }
        });
        add.addActionListener(e -> {
            try {
                validateDoctor(name, specialty, phoneField);
                doctorDAO.addDoctor(new Doctor(-1, name.getText().trim(), specialty.getText().trim(),
                    phoneField.getText().trim(), (String) status.getSelectedItem()));
                clearDoctorForm(name, specialty, phoneField, status); loadDoctors(find.getText()); refreshDashboard();
                info("Doctor added.");
            } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
              catch (SQLException ex) { error("Could not add doctor: " + ex.getMessage()); }
        });
        update.addActionListener(e -> {
            if (selectedDoctorId < 0) { error("Select a doctor first."); return; }
            try {
                validateDoctor(name, specialty, phoneField);
                doctorDAO.updateDoctor(new Doctor(selectedDoctorId, name.getText().trim(),
                    specialty.getText().trim(), phoneField.getText().trim(), (String) status.getSelectedItem()));
                clearDoctorForm(name, specialty, phoneField, status); loadDoctors(find.getText()); refreshDashboard();
                info("Doctor updated.");
            } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
              catch (SQLException ex) { error("Could not update doctor: " + ex.getMessage()); }
        });
        delete.addActionListener(e -> {
            if (selectedDoctorId < 0) { error("Select a doctor first."); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete selected doctor?", "Confirm",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                doctorDAO.deleteDoctor(selectedDoctorId);
                clearDoctorForm(name, specialty, phoneField, status); loadDoctors(find.getText()); refreshDashboard();
                info("Doctor deleted.");
            } catch (SQLException ex) { error("Could not delete doctor: " + ex.getMessage()); }
        });
        clear.addActionListener(e -> clearDoctorForm(name, specialty, phoneField, status));
        searchButton.addActionListener(e -> loadDoctors(find.getText()));
        showAll.addActionListener(e -> { find.setText(""); loadDoctors(""); });
        records.add(searchBar, BorderLayout.NORTH);
        records.add(new JScrollPane(doctorTable), BorderLayout.CENTER);
        outer.add(form, BorderLayout.WEST); outer.add(records, BorderLayout.CENTER);
        return outer;
    }

    private void validateDoctor(JTextField name, JTextField specialty, JTextField phoneField) {
        if (name.getText().trim().isEmpty() || specialty.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty())
            throw new IllegalArgumentException("Complete all doctor fields.");
        if (!phoneField.getText().trim().matches("\\+?[0-9]{7,15}"))
            throw new IllegalArgumentException("Phone must contain 7-15 digits, optionally starting with +.");
    }

    private void clearDoctorForm(JTextField name, JTextField specialty, JTextField phoneField,
                                 JComboBox<String> status) {
        selectedDoctorId = -1; name.setText(""); specialty.setText(""); phoneField.setText("");
        status.setSelectedItem("AVAILABLE"); doctorTable.clearSelection();
    }

    private void loadDoctors(String query) {
        try {
            doctorModel.setRowCount(0);
            for (Doctor d : doctorDAO.getDoctors(query))
                doctorModel.addRow(new Object[]{d.getDoctorId(), d.getName(), d.getSpecialization(),
                    d.getPhone(), d.getStatus()});
        } catch (SQLException ex) { error("Could not load doctors: " + ex.getMessage()); }
    }

    private void refreshDashboard() {
        try {
            totalValue.setText(String.valueOf(dashboardDAO.countAppointments()));
            bookedValue.setText(String.valueOf(dashboardDAO.countBooked()));
            cancelledValue.setText(String.valueOf(dashboardDAO.countCancelled()));
            doctorsValue.setText(String.valueOf(dashboardDAO.countDoctors()));
        } catch (SQLException ex) { error("Could not refresh dashboard: " + ex.getMessage()); }
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Appointment Details"));
        panel.setPreferredSize(new Dimension(315, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0;
        int row = 0;
        addField(panel, g, row++, "Patient name", patient);
        addField(panel, g, row++, "Phone number", phone);
        addField(panel, g, row++, "Doctor name", doctor);
        addField(panel, g, row++, "Date (YYYY-MM-DD)", date);
        addField(panel, g, row++, "Time (HH:MM, 24-hour)", time);

        g.gridy = row * 2;
        panel.add(new JLabel("Reason for visit"), g);
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        g.gridy = row * 2 + 1;
        panel.add(new JScrollPane(reason), g);
        row++;

        JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
        buttons.setOpaque(false);
        JButton book = new JButton("Book");
        JButton update = new JButton("Update");
        JButton cancel = new JButton("Cancel");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        book.addActionListener(e -> book());
        update.addActionListener(e -> update());
        cancel.addActionListener(e -> cancel());
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clearForm());
        buttons.add(book); buttons.add(update); buttons.add(cancel);
        buttons.add(delete); buttons.add(clear);

        g.gridy = row * 2;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTH;
        panel.add(buttons, g);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridy = row * 2;
        panel.add(new JLabel(label), g);
        g.gridy = row * 2 + 1;
        panel.add(field, g);
    }

    private JPanel buildRecords() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Appointment Records"));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Search by patient or ID:"));
        top.add(search);
        JButton find = new JButton("Search");
        JButton all = new JButton("Show All");
        find.addActionListener(e -> search());
        all.addActionListener(e -> { search.setText(""); loadAll(); });
        top.add(find);
        top.add(all);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fillFromRow();
        });
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private Appointment readForm() {
        String name = patient.getText().trim();
        String number = phone.getText().trim();
        String doctorName = doctor.getText().trim();
        String appointmentDate = date.getText().trim();
        String appointmentTime = time.getText().trim();
        String visitReason = reason.getText().trim();

        if (name.isEmpty() || number.isEmpty() || doctorName.isEmpty()
                || appointmentDate.isEmpty() || appointmentTime.isEmpty() || visitReason.isEmpty())
            throw new IllegalArgumentException("Please complete all fields.");
        if (!number.matches("\\+?[0-9]{7,15}"))
            throw new IllegalArgumentException("Phone must contain 7-15 digits, optionally starting with +.");
        try { LocalDate.parse(appointmentDate); }
        catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Use a valid date in YYYY-MM-DD format.");
        }
        try { LocalTime.parse(appointmentTime); }
        catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Use a valid time in HH:MM (24-hour) format.");
        }
        return new Appointment(selectedId, name, number, doctorName, appointmentDate,
            appointmentTime, visitReason, "BOOKED");
    }

    private void book() {
        try {
            dao.addAppointment(readForm());
            info("Appointment booked.");
            clearForm();
            loadAll();
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
          catch (SQLException ex) { error("Booking failed: " + ex.getMessage()); }
    }

    private void update() {
        if (selectedId < 0) { error("Select an appointment in the table first."); return; }
        try {
            if (dao.updateAppointment(readForm())) info("Appointment updated.");
            else error("Appointment not found.");
            clearForm(); loadAll();
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
          catch (SQLException ex) { error("Update failed: " + ex.getMessage()); }
    }

    private void cancel() {
        if (selectedId < 0) { error("Select an appointment in the table first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel this appointment?",
                "Confirm cancellation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            if (dao.cancelAppointment(selectedId)) info("Appointment marked as CANCELLED.");
            else error("Appointment not found.");
            clearForm(); loadAll();
        } catch (SQLException ex) { error("Cancellation failed: " + ex.getMessage()); }
    }

    private void delete() {
        if (selectedId < 0) { error("Select an appointment in the table first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Permanently delete this appointment?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            if (dao.deleteAppointment(selectedId)) info("Appointment deleted.");
            else error("Appointment not found.");
            clearForm(); loadAll();
        } catch (SQLException ex) { error("Deletion failed: " + ex.getMessage()); }
    }

    private void search() {
        String query = search.getText().trim();
        if (query.isEmpty()) { loadAll(); return; }
        try { showRows(dao.searchAppointments(query)); }
        catch (SQLException ex) { error("Search failed: " + ex.getMessage()); }
    }

    private void loadAll() {
        try { showRows(dao.getAllAppointments()); }
        catch (SQLException ex) { error("Could not load appointments: " + ex.getMessage()); }
    }

    private void showRows(List<Appointment> appointments) {
        model.setRowCount(0);
        for (Appointment a : appointments) {
            model.addRow(new Object[]{a.getAppointmentId(), a.getPatientName(), a.getPhone(),
                a.getDoctorName(), a.getAppointmentDate(), a.getAppointmentTime(),
                a.getReason(), a.getStatus()});
        }
        refreshDashboard();
    }

    private void fillFromRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;
        int row = table.convertRowIndexToModel(viewRow);
        selectedId = (int) model.getValueAt(row, 0);
        patient.setText(String.valueOf(model.getValueAt(row, 1)));
        phone.setText(String.valueOf(model.getValueAt(row, 2)));
        doctor.setText(String.valueOf(model.getValueAt(row, 3)));
        date.setText(String.valueOf(model.getValueAt(row, 4)));
        time.setText(String.valueOf(model.getValueAt(row, 5)));
        reason.setText(String.valueOf(model.getValueAt(row, 6)));
    }

    private void clearForm() {
        selectedId = -1;
        patient.setText(""); phone.setText(""); doctor.setText("");
        date.setText(""); time.setText(""); reason.setText("");
        table.clearSelection();
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Hospital Appointments", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
