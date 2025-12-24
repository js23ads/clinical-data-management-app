package view;

import controller.AppointmentController;
import controller.PatientController;
import model.Appointment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentPanel extends JPanel {

    private final AppointmentController controller;
    private final PatientController patientController;
    private JTable table;
    private DefaultTableModel tableModel;

    public AppointmentPanel(AppointmentController controller, PatientController patientController) {
        this.controller = controller;
        this.patientController = patientController;

        setLayout(new BorderLayout());
        buildHeader();
        buildTable();
        buildButtons();
        refreshTable();
    }

    /* =====================
       UI BUILDING
       ===================== */

    private void buildHeader() {
        JLabel title = new JLabel("Appointment Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(title);
        add(header, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] columns = {
                "ID", "Patient ID", "Clinician ID",
                "Date", "Time", "Type", "Status", "Reason"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void buildButtons() {
        JPanel actions = new JPanel();

        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        add.addActionListener(e -> openAddDialog());
        edit.addActionListener(e -> openEditDialog());
        delete.addActionListener(e -> removeAppointment());
        refresh.addActionListener(e -> refreshTable());

        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(refresh);

        add(actions, BorderLayout.SOUTH);
    }

    /* =====================
       TABLE DATA
       ===================== */

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment a : controller.fetchAll()) {
            tableModel.addRow(new Object[]{
                    a.getAppointmentID(),
                    a.getPatientID(),
                    a.getClinicianID(),
                    a.getAppointmentDate(),
                    a.getAppointmentTime(),
                    a.getAppointmentType(),
                    a.getStatus(),
                    a.getReasonForVisit()
            });
        }
    }

    /* =====================
       ADD
       ===================== */

    private void openAddDialog() {
        JTextField patientId = new JTextField();
        JTextField clinicianId = new JTextField("C001");
        JTextField facilityId = new JTextField("S001");
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField time = new JTextField("09:00");
        JTextField reason = new JTextField();

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.add(new JLabel("Patient ID")); form.add(patientId);
        form.add(new JLabel("Clinician ID")); form.add(clinicianId);
        form.add(new JLabel("Facility ID")); form.add(facilityId);
        form.add(new JLabel("Date (YYYY-MM-DD)")); form.add(date);
        form.add(new JLabel("Time (HH:MM)")); form.add(time);
        form.add(new JLabel("Reason")); form.add(reason);

        if (JOptionPane.showConfirmDialog(this, form, "Add Appointment",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            try {
                Appointment appointment = new Appointment(
                        controller.nextAppointmentId(),
                        patientId.getText(),
                        clinicianId.getText(),
                        facilityId.getText(),
                        LocalDate.parse(date.getText()),
                        LocalTime.parse(time.getText()),
                        15,
                        "Consultation",
                        "Scheduled",
                        reason.getText(),
                        "",
                        LocalDate.now(),
                        LocalDate.now()
                );

                controller.createAppointment(appointment);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Appointment added");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    /* =====================
       EDIT
       ===================== */

    private void openEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Appointment a = controller.findById(id);

        JTextField date = new JTextField(a.getAppointmentDate().toString());
        JTextField time = new JTextField(a.getAppointmentTime().toString());
        JComboBox<String> status = new JComboBox<>(
                new String[]{"Scheduled", "Completed", "Cancelled"}
        );
        status.setSelectedItem(a.getStatus());

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Date")); form.add(date);
        form.add(new JLabel("Time")); form.add(time);
        form.add(new JLabel("Status")); form.add(status);

        if (JOptionPane.showConfirmDialog(this, form, "Edit Appointment",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            controller.reviseAppointment(
                    id,
                    LocalDate.parse(date.getText()),
                    LocalTime.parse(time.getText()),
                    (String) status.getSelectedItem()
            );

            refreshTable();
            JOptionPane.showMessageDialog(this, "Appointment updated");
        }
    }

    /* =====================
       DELETE
       ===================== */

    private void removeAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(
                this,
                "Delete appointment " + id + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {

            controller.cancelAppointment(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Appointment deleted");
        }
    }
}
