package view;

import controller.PrescriptionController;
import controller.PatientController;
import model.Prescription;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class PrescriptionPanel extends JPanel {

    private final PrescriptionController controller;
    private final PatientController patientController;
    private JTable table;
    private DefaultTableModel tableModel;

    public PrescriptionPanel(PrescriptionController controller, PatientController patientController) {
        this.controller = controller;
        this.patientController = patientController;

        setLayout(new BorderLayout());
        buildHeader();
        buildTable();
        buildButtons();
        refreshTable();
    }

    /* =====================
       UI
       ===================== */

    private void buildHeader() {
        JLabel title = new JLabel("Prescription Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(title);
        add(header, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] columns = {
                "Prescription ID", "Patient ID", "Medication",
                "Dosage", "Frequency", "Duration", "Status", "Pharmacy"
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
        delete.addActionListener(e -> removePrescription());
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
        for (Prescription p : controller.listAll()) {
            tableModel.addRow(new Object[]{
                    p.getPrescriptionID(),
                    p.getPatientID(),
                    p.getMedicationName(),
                    p.getDosage(),
                    p.getFrequency(),
                    p.getDurationDays() + " days",
                    p.getStatus(),
                    p.getPharmacyName()
            });
        }
    }

    /* =====================
       ADD
       ===================== */

    private void openAddDialog() {
        JTextField patientId = new JTextField();
        JTextField medication = new JTextField();
        JTextField dosage = new JTextField();
        JTextField frequency = new JTextField();
        JTextField duration = new JTextField();
        JTextField quantity = new JTextField();
        JTextField instructions = new JTextField();
        JTextField pharmacy = new JTextField();

        JPanel form = new JPanel(new GridLayout(8, 2, 5, 5));
        form.add(new JLabel("Patient ID")); form.add(patientId);
        form.add(new JLabel("Medication")); form.add(medication);
        form.add(new JLabel("Dosage")); form.add(dosage);
        form.add(new JLabel("Frequency")); form.add(frequency);
        form.add(new JLabel("Duration (days)")); form.add(duration);
        form.add(new JLabel("Quantity")); form.add(quantity);
        form.add(new JLabel("Instructions")); form.add(instructions);
        form.add(new JLabel("Pharmacy")); form.add(pharmacy);

        if (JOptionPane.showConfirmDialog(
                this, form, "Add Prescription", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            try {
                Prescription prescription = new Prescription(
                        controller.nextPrescriptionId(),
                        patientId.getText(),
                        "C001",
                        "",
                        LocalDate.now(),
                        medication.getText(),
                        dosage.getText(),
                        frequency.getText(),
                        Integer.parseInt(duration.getText()),
                        Integer.parseInt(quantity.getText()),
                        instructions.getText(),
                        pharmacy.getText(),
                        "Issued",
                        LocalDate.now(),
                        null
                );

                controller.issue(prescription);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Prescription added");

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
            JOptionPane.showMessageDialog(this, "Select a prescription first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Prescription p = controller.findById(id);

        JTextField status = new JTextField(p.getStatus());
        JTextField notes = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Status")); form.add(status);
        form.add(new JLabel("Notes")); form.add(notes);

        if (JOptionPane.showConfirmDialog(
                this, form, "Edit Prescription", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            controller.revise(id, status.getText(), notes.getText());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Prescription updated");
        }
    }

    /* =====================
       DELETE
       ===================== */

    private void removePrescription() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a prescription first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(
                this, "Delete prescription " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {

            controller.remove(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Prescription deleted");
        }
    }
}
