package view;

import controller.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private PatientController patientController;
    private AppointmentController appointmentController;
    private PrescriptionController prescriptionController;
    private ReferralController referralController;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    public MainFrame() {
        initControllers();
        initFrame();
        loadInitialData();
        buildLayout();
    }

    /* =====================
       INITIAL SETUP
       ===================== */

    private void initControllers() {
        patientController = new PatientController();
        appointmentController = new AppointmentController();
        prescriptionController = new PrescriptionController();
        referralController = new ReferralController();
    }

    private void initFrame() {
        setTitle("Healthcare Management System");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    /* =====================
       MAIN LAYOUT
       ===================== */

    private void buildLayout() {
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);
    }

    /* =====================
       SIDEBAR (NAVIGATION)
       ===================== */

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(6, 1, 0, 10));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebar.setBackground(new Color(245, 245, 245));

        JLabel title = new JLabel("Healthcare System");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JButton patientBtn = new JButton("Patients");
        JButton appointmentBtn = new JButton("Appointments");
        JButton prescriptionBtn = new JButton("Prescriptions");
        JButton referralBtn = new JButton("Referrals");
        JButton exitBtn = new JButton("Exit");

        patientBtn.addActionListener(e -> showPanel("PATIENTS"));
        appointmentBtn.addActionListener(e -> showPanel("APPOINTMENTS"));
        prescriptionBtn.addActionListener(e -> showPanel("PRESCRIPTIONS"));
        referralBtn.addActionListener(e -> showPanel("REFERRALS"));
        exitBtn.addActionListener(e -> System.exit(0));

        sidebar.add(title);
        sidebar.add(patientBtn);
        sidebar.add(appointmentBtn);
        sidebar.add(prescriptionBtn);
        sidebar.add(referralBtn);
        sidebar.add(exitBtn);

        return sidebar;
    }

    /* =====================
       CONTENT (CARD LAYOUT)
       ===================== */

    private JPanel buildContentArea() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(
                new PatientPanel(patientController),
                "PATIENTS"
        );

        contentPanel.add(
                new AppointmentPanel(appointmentController, patientController),
                "APPOINTMENTS"
        );

        contentPanel.add(
                new PrescriptionPanel(prescriptionController, patientController),
                "PRESCRIPTIONS"
        );

        contentPanel.add(
                new ReferralPanel(referralController, patientController),
                "REFERRALS"
        );

        cardLayout.show(contentPanel, "PATIENTS"); // default view
        return contentPanel;
    }

    private void showPanel(String key) {
        cardLayout.show(contentPanel, key);
    }

    /* =====================
       DATA LOADING
       ===================== */

    private void loadInitialData() {
        try {
            patientController.loadFromCsv("data/patients.csv");
            appointmentController.importFromCsv("data/appointments.csv");
            prescriptionController.importFromCsv("data/prescriptions.csv");
            referralController.importFromCsv("data/referrals.csv");

            JOptionPane.showMessageDialog(
                    this,
                    "Data loaded successfully.",
                    "Startup Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load data.\n" + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
