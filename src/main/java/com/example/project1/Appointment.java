package com.example.project1;

public class Appointment {
    private final String code;
    private final String patientName;
    private final int patientAge;
    private String patientAmka;
    private String patientPhone;
    private final String doctorName;
    private final String specialty;
    private String dateStr;
    private String timeStr;
    private String status; // "Προσεχές", "Προηγούμενο", "Ακυρωμένο", "Ολοκληρωμένο"
    private boolean reminderEnabled;
    private String diagnosis;
    private String prescription;

    public Appointment(String code,
                       String patientName,
                       int patientAge,
                       String doctorName,
                       String specialty,
                       String dateStr,
                       String timeStr,
                       String status,
                       boolean reminderEnabled) {
        this.code = code;
        this.patientName = patientName;
        this.patientAge = patientAge;
        this.patientAmka = "—";
        this.patientPhone = "—";
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.dateStr = dateStr;
        this.timeStr = timeStr;
        this.status = status;
        this.reminderEnabled = reminderEnabled;
        this.diagnosis = "";
        this.prescription = "";
    }

    public String getCode() {
        return code;
    }

    public String getPatientName() {
        return patientName;
    }

    public int getPatientAge() {
        return patientAge;
    }

    public String getPatientAmka() {
        return patientAmka;
    }

    public void setPatientAmka(String patientAmka) {
        this.patientAmka = (patientAmka != null && !patientAmka.isBlank()) ? patientAmka : "—";
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = (patientPhone != null && !patientPhone.isBlank()) ? patientPhone : "—";
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getDateStr() {
        return dateStr;
    }

    public void setDateStr(String dateStr) {
        this.dateStr = dateStr;
    }

    public String getTimeStr() {
        return timeStr;
    }

    public void setTimeStr(String timeStr) {
        this.timeStr = timeStr;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis != null ? diagnosis : "";
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription != null ? prescription : "";
    }

    public String getReminderText() {
        if (!reminderEnabled || !"Προσεχές".equals(status)) {
            return "Υπενθύμιση ανενεργή";
        }
        return "Ειδοποίηση SMS/App ενεργή για " + dateStr + " στις " + timeStr;
    }

    @Override
    public String toString() {
        String rxInfo = (prescription != null && !prescription.isBlank())
                ? " | Συνταγή: " + prescription
                : "";
        return "[" + code + "] " + dateStr + " " + timeStr + " — " + doctorName
                + " (" + specialty + ") | " + status + " | " + getReminderText() + rxInfo;
    }
}