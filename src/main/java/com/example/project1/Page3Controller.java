package com.example.project1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class Page3Controller {

    private static final String DOCTOR_ACCESS_CODE = "DOC123";

    @FXML private BorderPane rootPane;
    @FXML private Label headerTitleLabel;
    @FXML private Label doctorSummaryLabel;
    @FXML private Button backButton;
    @FXML private Button largeFontButton;
    @FXML private VBox authBox;
    @FXML private Label doctorInfoTitleLabel;
    @FXML private Label authHintLabel;
    @FXML private Label docNameLabel;
    @FXML private TextField doctorNameField;
    @FXML private Label docSpecialtyLabel;
    @FXML private ComboBox<String> specialtyComboBox;
    @FXML private Label docPhoneLabel;
    @FXML private TextField doctorPhoneField;
    @FXML private Label docPasswordLabel;
    @FXML private PasswordField doctorPasswordField;
    @FXML private Button saveDoctorButton;
    @FXML private VBox workspaceBox;
    @FXML private VBox vacancyAlertBox;
    @FXML private Label vacancyTitleLabel;
    @FXML private Label vacancyDetailsLabel;
    @FXML private Button notifyWaitlistButton;
    @FXML private Label calendarTitleLabel;
    @FXML private Button dailyViewButton;
    @FXML private Button weeklyViewButton;
    @FXML private DatePicker slotDatePicker;
    @FXML private ComboBox<String> slotTimeComboBox;
    @FXML private TextField slotPatientField;
    @FXML private TextField slotAmkaField;
    @FXML private TextField slotPhoneField;
    @FXML private Button addSlotButton;
    @FXML private ListView<Appointment> scheduleListView;
    @FXML private Button modifySlotButton;
    @FXML private Button cancelSlotButton;
    @FXML private Label patientDetailsTitleLabel;
    @FXML private Label patientInfoLabel;
    @FXML private Label diagnosisLabel;
    @FXML private TextField diagnosisField;
    @FXML private Label prescriptionLabel;
    @FXML private TextArea prescriptionArea;
    @FXML private Button printPrescriptionButton;
    @FXML private Button completeVisitButton;
    @FXML private Label historyLabelTitle;
    @FXML private ListView<String> patientHistoryListView;
    @FXML private Label statusLabel;

    private static UserProfile savedDoctorProfile;
    private static boolean doctorAuthenticated = false;

    private final ObservableList<Appointment> filteredSchedule = FXCollections.observableArrayList();
    private final ObservableList<String> selectedPatientHistory = FXCollections.observableArrayList();
    private boolean largeFontEnabled = false;
    private boolean weeklyViewActive = false;
    private Appointment lastCancelledSlot;

    public void setLargeFontEnabled(boolean enabled) {
        this.largeFontEnabled = enabled;
        applyFontSettings();
    }

    @FXML
    public void initialize() {
        specialtyComboBox.setItems(FXCollections.observableArrayList(
                "Παθολογία", "Καρδιολογία", "Δερματολογία", "Ορθοπεδική"));
        specialtyComboBox.getSelectionModel().select("Καρδιολογία");

        slotDatePicker.setValue(LocalDate.now().plusDays(1));
        slotDatePicker.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate != null) {
                refreshScheduleView();
                selectFirstScheduleItemIfAvailable();
            }
        });

        doctorNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            refreshScheduleView();
            selectFirstScheduleItemIfAvailable();
        });

        slotTimeComboBox.setItems(FXCollections.observableArrayList(
                "09:00", "09:30", "10:30", "11:00", "12:00", "17:00", "17:30", "19:00"));
        slotTimeComboBox.getSelectionModel().selectFirst();

        if (savedDoctorProfile != null) {
            doctorNameField.setText(savedDoctorProfile.getFullName());
            specialtyComboBox.setValue(savedDoctorProfile.getSpecialtyOrOccupation());
            doctorPhoneField.setText(savedDoctorProfile.getPhone());
            updateDoctorSummary(savedDoctorProfile);
        } else {
            doctorNameField.setText("Δρ. Ελένη Κωνσταντίνου");
            doctorPhoneField.setText("2106543210");
        }

        workspaceBox.setDisable(!doctorAuthenticated);
        if (doctorAuthenticated) {
            saveDoctorButton.setText("Ενημέρωση Προφίλ");
            doctorPasswordField.setText(DOCTOR_ACCESS_CODE);
        }

        scheduleListView.setItems(filteredSchedule);
        scheduleListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Appointment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String rxTag = (item.getPrescription() != null && !item.getPrescription().isBlank())
                            ? " | Συνταγή ✓" : "";
                    setText("[" + item.getCode() + "] " + item.getDateStr() + " " + item.getTimeStr()
                            + " — Ασθενής: " + item.getPatientName()
                            + " (" + item.getSpecialty() + ") | " + item.getStatus() + rxTag);
                    setFont(Font.font(largeFontEnabled ? 17.0 : 13.5));
                }
            }
        });

        patientHistoryListView.setItems(selectedPatientHistory);
        patientHistoryListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setFont(Font.font(largeFontEnabled ? 16.5 : 13.0));
                }
            }
        });

        refreshScheduleView();
        selectFirstScheduleItemIfAvailable();
        applyFontSettings();
    }

    private String getActiveDoctorName() {
        if (savedDoctorProfile != null
                && savedDoctorProfile.getFullName() != null
                && !savedDoctorProfile.getFullName().isBlank()) {
            return savedDoctorProfile.getFullName().trim();
        }
        String fieldName = doctorNameField.getText() != null ? doctorNameField.getText().trim() : "";
        return fieldName.isEmpty() ? "Δρ. Ελένη Κωνσταντίνου" : fieldName;
    }

    private void selectFirstScheduleItemIfAvailable() {
        if (!filteredSchedule.isEmpty()) {
            scheduleListView.getSelectionModel().selectFirst();
        } else {
            scheduleListView.getSelectionModel().clearSelection();
        }
        onScheduleSelectionChanged();
    }

    @FXML
    private void onSaveDoctorProfile() {
        String name = doctorNameField.getText().trim();
        String specialty = specialtyComboBox.getValue();
        String phone = doctorPhoneField.getText().trim();
        String enteredCode = doctorPasswordField.getText().trim();

        if (name.isEmpty() || specialty == null) {
            showError("Παρακαλώ συμπληρώστε Ονοματεπώνυμο Ιατρού και Ειδικότητα.");
            return;
        }

        if (!DOCTOR_ACCESS_CODE.equals(enteredCode)) {
            doctorAuthenticated = false;
            workspaceBox.setDisable(true);
            showError("Μη έγκυρος κωδικός ιατρού. Χρησιμοποιήστε τον κωδικό δοκιμής: " + DOCTOR_ACCESS_CODE);
            return;
        }

        doctorAuthenticated = true;
        workspaceBox.setDisable(false);
        saveDoctorButton.setText("Ενημέρωση Προφίλ");

        savedDoctorProfile = new UserProfile(name, 0, "—", phone.isEmpty() ? "—" : phone, specialty, "DOCTOR");
        Page2AppointmentsController.registerDoctor(specialty, name);
        updateDoctorSummary(savedDoctorProfile);

        refreshScheduleView();
        selectFirstScheduleItemIfAvailable();

        statusLabel.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        statusLabel.setText("✔ Επιτυχής έλεγχος σύνδεσης ιατρού: " + name + " (" + specialty + "). Το ταμπλό ενεργοποιήθηκε.");
    }

    private void updateDoctorSummary(UserProfile profile) {
        doctorSummaryLabel.setText("Συνδεδεμένος Ιατρός: " + profile.getFullName()
                + " | Ειδικότητα: " + profile.getSpecialtyOrOccupation()
                + " | Τηλ.: " + profile.getPhone());
    }

    @FXML
    private void onDailyView() {
        weeklyViewActive = false;
        refreshScheduleView();
        selectFirstScheduleItemIfAvailable();
    }

    @FXML
    private void onWeeklyView() {
        weeklyViewActive = true;
        refreshScheduleView();
        selectFirstScheduleItemIfAvailable();
    }

    private void refreshScheduleView() {
        ObservableList<Appointment> all = Page2AppointmentsController.getSharedAppointments();
        filteredSchedule.clear();

        String activeDoctor = getActiveDoctorName();
        LocalDate baseDate = slotDatePicker.getValue() != null ? slotDatePicker.getValue() : LocalDate.now().plusDays(1);
        LocalDate endDate = weeklyViewActive ? baseDate.plusDays(6) : baseDate;

        for (Appointment app : all) {
            if (app.getDoctorName() == null || !activeDoctor.equalsIgnoreCase(app.getDoctorName().trim())) {
                continue;
            }

            try {
                LocalDate appDate = LocalDate.parse(app.getDateStr());
                if (weeklyViewActive) {
                    if (!appDate.isBefore(baseDate) && !appDate.isAfter(endDate)) {
                        filteredSchedule.add(app);
                    }
                } else {
                    if (appDate.equals(baseDate)
                            || "Προηγούμενο".equals(app.getStatus())
                            || "Ολοκληρωμένο".equals(app.getStatus())) {
                        filteredSchedule.add(app);
                    }
                }
            } catch (Exception ignored) {
                filteredSchedule.add(app);
            }
        }

        calendarTitleLabel.setText(weeklyViewActive
                ? "Εβδομαδιαίο Πρόγραμμα (" + activeDoctor + ")"
                : "Ημερήσιο Πρόγραμμα (" + activeDoctor + ")");
    }

    @FXML
    private void onAddSlot() {
        LocalDate date = slotDatePicker.getValue();
        String time = slotTimeComboBox.getValue();
        String patientName = slotPatientField.getText().trim();
        String patientAmka = slotAmkaField.getText().trim();
        String patientPhone = slotPhoneField.getText().trim();

        if (date == null || time == null) {
            showError("Επιλέξτε ημερομηνία και ώρα.");
            return;
        }

        if (!patientName.isEmpty()) {
            if (!patientAmka.matches("\\d{11}")) {
                showError("Για καταχώρηση ραντεβού ασθενούς απαιτείται έγκυρος ΑΜΚΑ (11 ψηφία).");
                return;
            }
            if (!patientPhone.matches("\\d{10}")) {
                showError("Για καταχώρηση ραντεβού ασθενούς απαιτείται έγκυρο τηλέφωνο (ακριβώς 10 ψηφία).");
                return;
            }
        }

        String doctorName = getActiveDoctorName();
        String specialty = specialtyComboBox.getValue() != null ? specialtyComboBox.getValue() : "Καρδιολογία";
        String dateStr = date.toString();

        for (Appointment existing : Page2AppointmentsController.getSharedAppointments()) {
            if ("Προσεχές".equals(existing.getStatus())
                    && doctorName.equalsIgnoreCase(existing.getDoctorName())
                    && dateStr.equals(existing.getDateStr())
                    && time.equals(existing.getTimeStr())) {
                showError("Υπάρχει ήδη προσεχές ραντεβού/slot στις " + dateStr + " (" + time + ").");
                return;
            }
        }

        String code = "DOC-" + (Page2AppointmentsController.getSharedAppointments().size() + 2001);
        boolean isFreeSlot = patientName.isEmpty();
        String finalPatientLabel = isFreeSlot ? "Διαθέσιμο Slot Ιατρού" : patientName;

        Appointment added = new Appointment(
                code,
                finalPatientLabel,
                0,
                doctorName,
                specialty,
                dateStr,
                time,
                "Προσεχές",
                false
        );

        if (!isFreeSlot) {
            added.setPatientAmka(patientAmka);
            added.setPatientPhone(patientPhone);
        }

        Page2AppointmentsController.getSharedAppointments().add(0, added);
        refreshScheduleView();
        scheduleListView.getSelectionModel().select(added);
        onScheduleSelectionChanged();

        slotPatientField.clear();
        slotAmkaField.clear();
        slotPhoneField.clear();

        statusLabel.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        statusLabel.setText(isFreeSlot
                ? "Προστέθηκε ελεύθερο slot [" + code + "] στις " + dateStr + " (" + time + ")."
                : "Καταχωρήθηκε ραντεβού [" + code + "] για τον/την " + patientName + " (ΑΜΚΑ: " + patientAmka + ").");
    }

    @FXML
    private void onModifySlot() {
        Appointment selected = scheduleListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού/slot από τη λίστα.");
            return;
        }

        LocalDate newDate = slotDatePicker.getValue();
        String newTime = slotTimeComboBox.getValue();
        if (newDate == null || newTime == null) {
            showError("Επιλέξτε νέα ημερομηνία και ώρα.");
            return;
        }

        selected.setDateStr(newDate.toString());
        selected.setTimeStr(newTime);
        selected.setStatus("Προσεχές");
        refreshScheduleView();
        scheduleListView.refresh();

        statusLabel.setStyle("-fx-text-fill: #0369a1; -fx-font-weight: bold;");
        statusLabel.setText("Τροποποιήθηκε το [" + selected.getCode() + "] για "
                + selected.getDateStr() + " στις " + selected.getTimeStr() + ".");
    }

    @FXML
    private void onCancelSlot() {
        Appointment selected = scheduleListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού/slot προς ακύρωση.");
            return;
        }

        selected.setStatus("Ακυρωμένο");
        selected.setReminderEnabled(false);
        lastCancelledSlot = selected;

        refreshScheduleView();
        scheduleListView.refresh();
        onScheduleSelectionChanged();

        vacancyAlertBox.setVisible(true);
        vacancyAlertBox.setManaged(true);
        vacancyTitleLabel.setText("⚠ Κενό Slot από Ακύρωση [" + selected.getCode() + "]");
        vacancyDetailsLabel.setText("Δημιουργήθηκε κενό στις " + selected.getDateStr()
                + " (" + selected.getTimeStr() + ") με τον/την " + selected.getDoctorName()
                + ". Μπορείτε να ειδοποιήσετε άμεσα ασθενή από τη λίστα αναμονής.");

        statusLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        statusLabel.setText("Ακυρώθηκε το [" + selected.getCode() + "]. Ενεργοποιήθηκε ειδοποίηση κενού slot.");
    }

    @FXML
    private void onNotifyWaitlist() {
        String slotInfo = lastCancelledSlot != null
                ? lastCancelledSlot.getDateStr() + " στις " + lastCancelledSlot.getTimeStr()
                : "το διαθέσιμο slot";

        statusLabel.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        statusLabel.setText("✔ Στάλθηκε ειδοποίηση κενού slot στη λίστα αναμονής για " + slotInfo + ".");
    }

    @FXML
    private void onSaveAndCompleteVisit() {
        Appointment selected = scheduleListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού ασθενούς για καταχώρηση διάγνωσης/συνταγής.");
            return;
        }

        String diag = diagnosisField.getText().trim();
        String rx = prescriptionArea.getText().trim();

        if (diag.isEmpty() && rx.isEmpty()) {
            showError("Γράψτε διάγνωση/σημείωση ή συνταγή πριν την ολοκλήρωση της επίσκεψης.");
            return;
        }

        selected.setDiagnosis(diag);
        selected.setPrescription(rx);
        selected.setStatus("Ολοκληρωμένο");
        selected.setReminderEnabled(false);

        scheduleListView.refresh();
        onScheduleSelectionChanged();

        statusLabel.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        statusLabel.setText("✔ Αποθηκεύτηκαν διάγνωση/συνταγή και ολοκληρώθηκε το ραντεβού [" + selected.getCode() + "].");
    }

    @FXML
    private void onPrintPrescription() {
        Appointment selected = scheduleListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού για εκτύπωση συνταγής.");
            return;
        }

        String docName = getActiveDoctorName();
        String diag = diagnosisField.getText().trim().isEmpty()
                ? (selected.getDiagnosis().isEmpty() ? "—" : selected.getDiagnosis())
                : diagnosisField.getText().trim();
        String rx = prescriptionArea.getText().trim().isEmpty()
                ? (selected.getPrescription().isEmpty() ? "Δεν καταχωρήθηκε φαρμακευτική αγωγή." : selected.getPrescription())
                : prescriptionArea.getText().trim();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Εκτύπωση Συνταγής & Ιατρικής Σημείωσης");
        alert.setHeaderText("Ιατρική Συνταγή — Κωδικός Ραντεβού: " + selected.getCode());
        alert.setContentText(
                "Ιατρός: " + docName + " (" + selected.getSpecialty() + ")\n" +
                        "Ασθενής: " + selected.getPatientName() +
                        (selected.getPatientAge() > 0 ? " (" + selected.getPatientAge() + " ετών)" : "") +
                        "\nΑΜΚΑ: " + selected.getPatientAmka() + " | Τηλ.: " + selected.getPatientPhone() + "\n" +
                        "Ημερομηνία / Ώρα: " + selected.getDateStr() + " " + selected.getTimeStr() + "\n\n" +
                        "Διάγνωση / Σημείωση:\n" + diag + "\n\n" +
                        "Συνταγή / Οδηγίες Αγωγής:\n" + rx
        );
        alert.showAndWait();

        statusLabel.setStyle("-fx-text-fill: #0284c7; -fx-font-weight: bold;");
        statusLabel.setText("Εμφανίστηκε η συνταγή προς εκτύπωση για τον ασθενή " + selected.getPatientName() + ".");
    }

    @FXML
    private void onScheduleSelectionChanged() {
        Appointment selected = scheduleListView.getSelectionModel().getSelectedItem();
        selectedPatientHistory.clear();

        if (selected == null) {
            patientInfoLabel.setText("Δεν υπάρχουν καταχωρημένα ραντεβού για τον επιλεγμένο ιατρό / ημερομηνία.");
            diagnosisField.clear();
            prescriptionArea.clear();
            return;
        }

        patientInfoLabel.setText("Ασθενής: " + selected.getPatientName()
                + (selected.getPatientAge() > 0 ? " (" + selected.getPatientAge() + " ετών)" : "")
                + "\nΤηλέφωνο: " + selected.getPatientPhone()
                + "\nΑΜΚΑ: " + selected.getPatientAmka()
                + "\nΚατάσταση: " + selected.getStatus());

        diagnosisField.setText(selected.getDiagnosis());
        prescriptionArea.setText(selected.getPrescription());

        List<Appointment> all = Page2AppointmentsController.getSharedAppointments();
        for (Appointment app : all) {
            if (app.getPatientName().equals(selected.getPatientName())) {
                String extra = "";
                if (app.getDiagnosis() != null && !app.getDiagnosis().isBlank()) {
                    extra += " | Διάγνωση: " + app.getDiagnosis();
                }
                if (app.getPrescription() != null && !app.getPrescription().isBlank()) {
                    extra += " | Συνταγή: " + app.getPrescription();
                }
                selectedPatientHistory.add(app.getDateStr() + " " + app.getTimeStr()
                        + " — " + app.getDoctorName() + " [" + app.getStatus() + "]" + extra);
            }
        }

        if (selectedPatientHistory.isEmpty()) {
            selectedPatientHistory.add("Δεν υπάρχουν προηγούμενες καταγεγραμμένες επισκέψεις.");
        }
    }

    @FXML
    private void onToggleLargeFont() {
        largeFontEnabled = !largeFontEnabled;
        applyFontSettings();
    }

    private void applyFontSettings() {
        double titleSize = largeFontEnabled ? 28.0 : 22.0;
        double sectionSize = largeFontEnabled ? 19.5 : 16.0;
        double bodySize = largeFontEnabled ? 17.0 : 13.5;

        rootPane.setStyle(largeFontEnabled
                ? "-fx-background-color: #f8fafc; -fx-font-size: 16.5px;"
                : "-fx-background-color: #f8fafc; -fx-font-size: 13.5px;");

        headerTitleLabel.setFont(Font.font("System", FontWeight.BOLD, titleSize));
        doctorSummaryLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        doctorInfoTitleLabel.setFont(Font.font("System", FontWeight.BOLD, sectionSize));
        authHintLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        calendarTitleLabel.setFont(Font.font("System", FontWeight.BOLD, sectionSize));
        patientDetailsTitleLabel.setFont(Font.font("System", FontWeight.BOLD, sectionSize));

        docNameLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        docSpecialtyLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        docPhoneLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        docPasswordLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        diagnosisLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        prescriptionLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        doctorNameField.setFont(Font.font(bodySize));
        doctorPhoneField.setFont(Font.font(bodySize));
        doctorPasswordField.setFont(Font.font(bodySize));
        slotPatientField.setFont(Font.font(bodySize));
        slotAmkaField.setFont(Font.font(bodySize));
        slotPhoneField.setFont(Font.font(bodySize));
        diagnosisField.setFont(Font.font(bodySize));
        prescriptionArea.setFont(Font.font(bodySize));
        patientInfoLabel.setFont(Font.font(bodySize));
        historyLabelTitle.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        backButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        largeFontButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        saveDoctorButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        dailyViewButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        weeklyViewButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        addSlotButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        modifySlotButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        cancelSlotButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        printPrescriptionButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        completeVisitButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        completeVisitButton.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;");

        notifyWaitlistButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        scheduleListView.refresh();
        patientHistoryListView.refresh();
        largeFontButton.setText(largeFontEnabled ? "A- Κανονικά Γράμματα" : "A+ Μεγάλα Γράμματα");
    }

    @FXML
    private void onBackToPage1() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page1-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Επιλογή Ρόλου");
            stage.setScene(new Scene(root, 820, 540));
        } catch (IOException e) {
            showError("Αδυναμία επιστροφής στην αρχική οθόνη.");
        }
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }
}