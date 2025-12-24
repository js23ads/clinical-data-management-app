package view;

import controller.*;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ReferralPanel extends JPanel {

    private final ReferralController controller;
    private final PatientController patientController;
    private JTable table;
    private DefaultTableModel tableModel;

    public ReferralPanel(ReferralController controller, PatientController patientController) {
        this.controller = controller;
        this.patientController = patientController;

        setLayout(new BorderLayout());
        buildHeader();
        buildTable();
        buildButtons();
        refreshTable();
    }

    /* =====================
       UI BUILD
       ===================== */

    private void buildHeader() {
        JLabel title = new JLabel("Referral Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(title);
        add(header, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] columns = {
                "Referral ID", "Patient ID", "Referring Dr",
                "Specialist", "Reason", "Urgency", "Status"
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
        JButton email = new JButton("Generate Email");
        JButton refresh = new JButton("Refresh");

        add.addActionListener(e -> openAddDialog());
        edit.addActionListener(e -> openEditDialog());
        delete.addActionListener(e -> removeReferral());
        email.addActionListener(e -> generateEmail());
        refresh.addActionListener(e -> refreshTable());

        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(email);
        actions.add(refresh);

        add(actions, BorderLayout.SOUTH);
    }

    /* =====================
       TABLE DATA
       ===================== */

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Referral r : controller.listAll()) {
            tableModel.addRow(new Object[]{
                    r.getReferralID(),
                    r.getPatientID(),
                    r.getReferringClinicianID(),
                    r.getReferredToClinicianID(),
                    r.getReferralReason(),
                    r.getUrgencyLevel(),
                    r.getStatus()
            });
        }
    }

    /* =====================
       ADD
       ===================== */

    private void openAddDialog() {
        JTextField patientId = new JTextField();
        JTextField reason = new JTextField();
        JTextArea summary = new JTextArea(3, 15);
        JTextField investigations = new JTextField();
        JComboBox<String> urgency =
                new JComboBox<>(new String[]{"Routine", "Urgent", "Emergency"});

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("Patient ID")); form.add(patientId);
        form.add(new JLabel("Reason")); form.add(reason);
        form.add(new JLabel("Summary")); form.add(new JScrollPane(summary));
        form.add(new JLabel("Investigations")); form.add(investigations);
        form.add(new JLabel("Urgency")); form.add(urgency);

        if (JOptionPane.showConfirmDialog(
                this, form, "Add Referral", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            Referral referral = new Referral(
                    controller.nextReferralId(),
                    patientId.getText(),
                    "C001",
                    "C005",
                    "S001",
                    "H001",
                    LocalDate.now(),
                    (String) urgency.getSelectedItem(),
                    reason.getText(),
                    summary.getText(),
                    investigations.getText(),
                    "New",
                    "",
                    "",
                    LocalDate.now(),
                    LocalDate.now()
            );

            controller.submitReferral(referral);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Referral added");
        }
    }

    /* =====================
       EDIT
       ===================== */

    private void openEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a referral first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Referral r = controller.findById(id);

        JTextField status = new JTextField(r.getStatus());
        JTextField notes = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Status")); form.add(status);
        form.add(new JLabel("Notes")); form.add(notes);

        if (JOptionPane.showConfirmDialog(
                this, form, "Edit Referral", JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION) {

            controller.reviseReferral(id, status.getText(), notes.getText());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Referral updated");
        }
    }

    /* =====================
       DELETE
       ===================== */

    private void removeReferral() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a referral first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(
                this, "Delete referral " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {

            controller.removeReferral(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Referral deleted");
        }
    }

    /* =====================
       EMAIL (Singleton)
       ===================== */

    private void generateEmail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a referral first");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Referral r = controller.findById(id);

        Patient p = patientController.findById(r.getPatientID());
        String patientName =
                (p != null) ? p.getFirstName() + " " + p.getLastName() : "Unknown";

        ReferralManager manager = ReferralManager.getInstance();

        String email = manager.buildReferralEmail(
                r,
                patientName,
                "Dr. David Thompson",
                "Dr. Richard Evans",
                "Heartlands Hospital"
        );

        manager.persistEmail(email, id);
        manager.syncEhr(r);

        JOptionPane.showMessageDialog(
                this,
                "Referral email generated and saved.\nSingleton pattern used.",
                "Email Generated",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
