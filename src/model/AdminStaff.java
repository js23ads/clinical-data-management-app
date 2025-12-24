package model;

import java.util.ArrayList;
import java.util.List;

public class AdminStaff {

    private final String staffID;
    private final String name;
    private final String role;

    private final List<Appointment> managedAppointments;

    public AdminStaff(String staffID, String name, String role) {
        this.staffID = staffID;
        this.name = name;
        this.role = role;
        this.managedAppointments = new ArrayList<>();
    }

    public void registerPatient() {
        // intentionally left blank
    }

    public void manageAppointments(Appointment appointment) {
        managedAppointments.add(appointment);
    }

    public String getStaffID() {
        return staffID;
    }

    public String getName() {
        return name;
    }
}
