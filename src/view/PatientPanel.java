package view;

import controller.PatientController;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class PatientPanel extends JPanel {

    private final PatientController patientController;
    private JTable patientTable;
    private DefaultTableModel model;

    public PatientPanel(PatientController controller) {
        this.patientController = controller;
        configureLayout();
        buildHeader();
        buildTable();
        buildActions();
        reloadData();
    }

    /* =====================
       UI CONSTRUCTION
       ===================== */

    private void configureLayout() {
        setLayout(new BorderLayout(10, 10));
    }

    private void buildHeader() {
        JLabel heading = new JLabel("Patient Management");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(heading);
        add(header, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] headers = {
                "Patient ID", "First Name", "Last Name",
                "NHS Number", "DOB", "Gender", "Phone", "Email"
        };

        model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        patientTable = new JTable(model);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(patientTable), BorderLayout.CENTER);
    }

    private void buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton removeBtn = new JButton("Delete");
        JButton reloadBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> openEditDialog());
        removeBtn.addActionListener(e -> removeSelected());
        reloadBtn.addActionListener(e -> reloadData());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(removeBtn);
        actions.add(reloadBtn);

        add(actions, BorderLayout.SOUTH);
    }

    /* =====================
       DATA DISPLAY
       ===================== */

    private void reloadData() {
        model.setRowCount(0);
        List<Patient> allPatients = patientController.listAll();

        for (Patient p : allPatients) {
            model.addRow(new Object[]{
                    p.getPatientID(),
                    p.getFirstName(),
                    p.getLastName(),
                    p.getNhsNumber(),
                    p.getDateOfBirth(),
                    p.getGender(),
                    p.getPhoneNumber(),
                    p.getEmail()
            });
        }
    }

    /* =====================
       ADD PATIENT
       ===================== */

    private void openAddDialog() {
        JTextField fn = new JTextField();
        JTextField ln = new JTextField();
        JTextField dob = new JTextField("1990-01-01");
        JTextField nhs = new JTextField();
        JTextField gender = new JTextField("M");
        JTextField phone = new JTextField();
        JTextField email = new JTextField();
        JTextField address = new JTextField();
        JTextField postcode = new JTextField();
        JTextField emergencyName = new JTextField();
        JTextField emergencyPhone = new JTextField();

        JPanel form = createForm(
                "First Name", fn,
                "Last Name", ln,
                "Date of Birth (YYYY-MM-DD)", dob,
                "NHS Number", nhs,
                "Gender", gender,
                "Phone", phone,
                "Email", email,
                "Address", address,
                "Postcode", postcode,
                "Emergency Contact", emergencyName,
                "Emergency Phone", emergencyPhone
        );

        if (confirm(form, "Register Patient")) {
            try {
                String id = patientController.nextPatientId();

                Patient patient = new Patient(
                        id,
                        fn.getText(),
                        ln.getText(),
                        LocalDate.parse(dob.getText()),
                        nhs.getText(),
                        gender.getText(),
                        phone.getText(),
                        email.getText(),
                        address.getText(),
                        postcode.getText(),
                        emergencyName.getText(),
                        emergencyPhone.getText(),
                        LocalDate.now(),
                        "S001"
                );

                patientController.registerPatient(patient);
                reloadData();

                notify("Patient added successfully.\nID: " + id, "Success");

            } catch (Exception ex) {
                alert("Invalid input.\nExpected date format: YYYY-MM-DD");
            }
        }
    }

    /* =====================
       EDIT PATIENT
       ===================== */

    private void openEditDialog() {
        Patient selected = getSelectedPatient();
        if (selected == null) return;

        JTextField phone = new JTextField(selected.getPhoneNumber());
        JTextField email = new JTextField(selected.getEmail());
        JTextField address = new JTextField(selected.getAddress());
        JTextField postcode = new JTextField(selected.getPostcode());

        JPanel form = createForm(
                "Phone", phone,
                "Email", email,
                "Address", address,
                "Postcode", postcode
        );

        if (confirm(form, "Update Patient")) {
            patientController.reviseContactDetails(
                    selected.getPatientID(),
                    address.getText(),
                    phone.getText(),
                    email.getText()
            );
            reloadData();
            notify("Patient details updated.", "Updated");
        }
    }

    /* =====================
       DELETE PATIENT
       ===================== */

    private void removeSelected() {
        Patient selected = getSelectedPatient();
        if (selected == null) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete patient: " + selected.getFirstName() + " " + selected.getLastName() + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            patientController.removePatient(selected.getPatientID());
            reloadData();
            notify("Patient removed.", "Deleted");
        }
    }

    /* =====================
       HELPERS
       ===================== */

    private Patient getSelectedPatient() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            alert("Please select a patient first.");
            return null;
        }

        String id = (String) model.getValueAt(row, 0);
        return patientController.findById(id);
    }

    private JPanel createForm(Object... fields) {
        JPanel panel = new JPanel(new GridLayout(fields.length / 2, 2, 5, 5));
        for (int i = 0; i < fields.length; i += 2) {
            panel.add(new JLabel(fields[i].toString()));
            panel.add((Component) fields[i + 1]);
        }
        return panel;
    }

    private boolean confirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(
                this, panel, title, JOptionPane.OK_CANCEL_OPTION
        ) == JOptionPane.OK_OPTION;
    }

    private void notify(String msg, String title) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void alert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
