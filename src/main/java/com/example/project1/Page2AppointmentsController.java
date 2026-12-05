package com.example.project1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Page2AppointmentsController {

    @FXML private BorderPane rootPane;
    @FXML private Label headerTitleLabel;
    @FXML private Label patientSummaryLabel;
    @FXML private Button backButton;
    @FXML private Button largeFontButton;
    @FXML private Label bookingSectionLabel;
    @FXML private Label specialtyLabel;
    @FXML private ComboBox<String> specialtyComboBox;
    @FXML private Label doctorLabel;
    @FXML private ComboBox<String> doctorComboBox;
    @FXML private Label dateLabel;
    @FXML private DatePicker datePicker;
    @FXML private Label timeZoneLabel;
    @FXML private ToggleButton allTimesBtn;
    @FXML private ToggleButton morningTimesBtn;
    @FXML private ToggleButton afternoonTimesBtn;
    @FXML private Label timeLabel;
    @FXML private ComboBox<String> timeComboBox;
    @FXML private CheckBox reminderCheckBox;
    @FXML private Button bookButton;
    @FXML private VBox confirmationBox;
    @FXML private Label confirmationTitleLabel;
    @FXML private Label confirmationDetailsLabel;
    @FXML private Label reminderBannerLabel;
    @FXML private Label listSectionLabel;
    @FXML private Button modifyButton;
    @FXML private Button cancelButton;
    @FXML private ListView<Appointment> appointmentsListView;
    @FXML private Label feedbackLabel;

    private static final ObservableList<Appointment> APPOINTMENTS = FXCollections.observableArrayList();
    private static final Map<String, List<String>> DOCTORS_BY_SPECIALTY = new LinkedHashMap<>();
    private static final AtomicInteger CODE_COUNTER = new AtomicInteger(1002);
    private static boolean demoHistoryInitialized = false;
    private static boolean doctorsInitialized = false;

    private final ToggleGroup timeZoneGroup = new ToggleGroup();
    private boolean largeFontEnabled = false;
    private UserProfile activePatient;

    public static ObservableList<Appointment> getSharedAppointments() {
        return APPOINTMENTS;
    }

    public static Map<String, List<String>> getSharedDoctorsBySpecialty() {
        ensureDoctorsInitialized();
        return DOCTORS_BY_SPECIALTY;
    }

    public static void registerDoctor(String specialty, String doctorName) {
        ensureDoctorsInitialized();
        if (specialty == null || specialty.isBlank() || doctorName == null || doctorName.isBlank()) {
            return;
        }

        String cleanSpecialty = specialty.trim();
        String cleanDoctorName = doctorName.trim();

        for (List<String> doctorsInSpecialty : DOCTORS_BY_SPECIALTY.values()) {
            doctorsInSpecialty.removeIf(name -> name.equalsIgnoreCase(cleanDoctorName));
        }

        List<String> targetList = DOCTORS_BY_SPECIALTY.computeIfAbsent(cleanSpecialty, k -> new ArrayList<>());
        targetList.add(0, cleanDoctorName);
    }

    private static void ensureDoctorsInitialized() {
        if (!doctorsInitialized) {
            doctorsInitialized = true;
            DOCTORS_BY_SPECIALTY.put("Παθολογία", new ArrayList<>(List.of("Δρ. Νίκος Παπαδόπουλος", "Δρ. Μαρία Ιωάννου")));
            DOCTORS_BY_SPECIALTY.put("Καρδιολογία", new ArrayList<>(List.of("Δρ. Ελένη Κωνσταντίνου", "Δρ. Γιώργος Δημητρίου")));
            DOCTORS_BY_SPECIALTY.put("Δερματολογία", new ArrayList<>(List.of("Δρ. Σοφία Βλάχου")));
            DOCTORS_BY_SPECIALTY.put("Ορθοπεδική", new ArrayList<>(List.of("Δρ. Κώστας Αντωνίου")));
        }
    }

    public void setLargeFontEnabled(boolean enabled) {
        this.largeFontEnabled = enabled;
        applyFontSettings();
    }

    public void setPatientProfile(UserProfile profile) {
        this.activePatient = profile;
        if (profile != null) {
            patientSummaryLabel.setText("Ασθενής: " + profile.getFullName()
                    + " (" + profile.getAge() + " ετών) | ΑΜΚΑ: " + profile.getAmka()
                    + " | Τηλ.: " + profile.getPhone());
        } else {
            patientSummaryLabel.setText("Ασθενής: Επισκέπτης");
        }
    }

    @FXML
    public void initialize() {
        reloadSpecialtiesAndDoctors();

        datePicker.setValue(LocalDate.now().plusDays(1));

        if (allTimesBtn != null && morningTimesBtn != null && afternoonTimesBtn != null) {
            allTimesBtn.setToggleGroup(timeZoneGroup);
            morningTimesBtn.setToggleGroup(timeZoneGroup);
            afternoonTimesBtn.setToggleGroup(timeZoneGroup);
            allTimesBtn.setSelected(true);
        }

        doctorComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateAvailableTimes());
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> updateAvailableTimes());

        initSampleHistoryIfNeeded();
        updateAvailableTimes();

        appointmentsListView.setItems(APPOINTMENTS);
        appointmentsListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Appointment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setFont(Font.font(largeFontEnabled ? 17.0 : 13.5));
                }
            }
        });

        applyFontSettings();
    }

    private void reloadSpecialtiesAndDoctors() {
        Map<String, List<String>> map = getSharedDoctorsBySpecialty();
        String previousSpecialty = specialtyComboBox.getValue();
        specialtyComboBox.setItems(FXCollections.observableArrayList(map.keySet()));

        if (previousSpecialty != null && map.containsKey(previousSpecialty)) {
            specialtyComboBox.setValue(previousSpecialty);
        } else {
            specialtyComboBox.getSelectionModel().selectFirst();
        }
        onSpecialtyChanged();
    }

    private void initSampleHistoryIfNeeded() {
        if (!demoHistoryInitialized) {
            demoHistoryInitialized = true;
            APPOINTMENTS.add(new Appointment(
                    "APT-1001",
                    "Προηγούμενος Ασθενής",
                    42,
                    "Δρ. Νίκος Παπαδόπουλος",
                    "Παθολογία",
                    LocalDate.now().minusDays(14).toString(),
                    "10:30",
                    "Προηγούμενο",
                    false
            ));
        }
    }

    @FXML
    private void onSpecialtyChanged() {
        String selectedSpecialty = specialtyComboBox.getValue();
        Map<String, List<String>> map = getSharedDoctorsBySpecialty();
        if (selectedSpecialty != null && map.containsKey(selectedSpecialty)) {
            doctorComboBox.setItems(FXCollections.observableArrayList(map.get(selectedSpecialty)));
            doctorComboBox.getSelectionModel().selectFirst();
        }
        updateAvailableTimes();
    }

    @FXML
    private void onTimeZoneChanged() {
        if (timeZoneGroup.getSelectedToggle() == null && allTimesBtn != null) {
            allTimesBtn.setSelected(true);
        }
        updateTimeZoneButtonStyles();
        updateAvailableTimes();
    }

    private void updateTimeZoneButtonStyles() {
        if (allTimesBtn == null || morningTimesBtn == null || afternoonTimesBtn == null) {
            return;
        }
        double size = largeFontEnabled ? 16.5 : 13.5;
        String activeStyle = "-fx-background-color: #0284C7; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-background-radius: 6; -fx-font-size: " + size + "px;";
        String inactiveStyle = "-fx-background-color: #E0F2FE; -fx-text-fill: #0369A1; -fx-font-weight: bold; "
                + "-fx-background-radius: 6; -fx-font-size: " + size + "px;";

        allTimesBtn.setStyle(allTimesBtn.isSelected() ? activeStyle : inactiveStyle);
        morningTimesBtn.setStyle(morningTimesBtn.isSelected() ? activeStyle : inactiveStyle);
        afternoonTimesBtn.setStyle(afternoonTimesBtn.isSelected() ? activeStyle : inactiveStyle);
    }

    private void updateAvailableTimes() {
        List<String> allTimes = List.of("09:00", "09:30", "10:30", "11:00", "12:00", "17:00", "17:30", "19:00");
        boolean onlyMorning = morningTimesBtn != null && morningTimesBtn.isSelected();
        boolean onlyAfternoon = afternoonTimesBtn != null && afternoonTimesBtn.isSelected();

        String selectedDoctor = doctorComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();
        String selectedDateStr = selectedDate != null ? selectedDate.toString() : null;

        List<String> filtered = new ArrayList<>();
        for (String time : allTimes) {
            int hour = Integer.parseInt(time.split(":")[0]);
            if (onlyMorning && hour >= 13) {
                continue;
            }
            if (onlyAfternoon && hour < 13) {
                continue;
            }

            boolean isBooked = false;
            if (selectedDoctor != null && selectedDateStr != null) {
                for (Appointment existing : APPOINTMENTS) {
                    if ("Προσεχές".equals(existing.getStatus())
                            && selectedDoctor.equals(existing.getDoctorName())
                            && selectedDateStr.equals(existing.getDateStr())
                            && time.equals(existing.getTimeStr())) {
                        isBooked = true;
                        break;
                    }
                }
            }

            if (!isBooked) {
                filtered.add(time);
            }
        }

        String previousTime = timeComboBox.getValue();
        timeComboBox.setItems(FXCollections.observableArrayList(filtered));
        if (previousTime != null && filtered.contains(previousTime)) {
            timeComboBox.setValue(previousTime);
        } else if (!filtered.isEmpty()) {
            timeComboBox.getSelectionModel().selectFirst();
        } else {
            timeComboBox.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void onBookAppointment() {
        String specialty = specialtyComboBox.getValue();
        String doctor = doctorComboBox.getValue();
        LocalDate date = datePicker.getValue();
        String time = timeComboBox.getValue();
        boolean reminder = reminderCheckBox.isSelected();

        if (specialty == null || doctor == null || date == null || time == null) {
            showError("Παρακαλώ επιλέξτε ειδικότητα, ιατρό, ημερομηνία και διαθέσιμη ώρα.");
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            showError("Η ημερομηνία του ραντεβού δεν μπορεί να είναι στο παρελθόν.");
            return;
        }

        String patientName = activePatient != null ? activePatient.getFullName() : "Επισκέπτης";
        String dateStr = date.toString();

        for (Appointment existing : APPOINTMENTS) {
            if ("Προσεχές".equals(existing.getStatus())
                    && dateStr.equals(existing.getDateStr())
                    && time.equals(existing.getTimeStr())) {

                if (doctor.equals(existing.getDoctorName())) {
                    showError("Υπάρχει ήδη προσεχές ραντεβού με τον/την " + doctor
                            + " στις " + dateStr + " (" + time + "). Ακυρώστε το ή επιλέξτε άλλη ώρα.");
                    return;
                }

                if (patientName.equals(existing.getPatientName())) {
                    showError("Έχετε ήδη προγραμματισμένο ραντεβού στις " + dateStr
                            + " στις " + time + ". Επιλέξτε διαφορετική ώρα.");
                    return;
                }
            }
        }

        int patientAge = activePatient != null ? activePatient.getAge() : 0;
        String code = "APT-" + CODE_COUNTER.getAndIncrement();

        Appointment created = new Appointment(
                code,
                patientName,
                patientAge,
                doctor,
                specialty,
                dateStr,
                time,
                "Προσεχές",
                reminder
        );
        if (activePatient != null) {
            created.setPatientAmka(activePatient.getAmka());
            created.setPatientPhone(activePatient.getPhone());
        }

        APPOINTMENTS.add(0, created);
        appointmentsListView.getSelectionModel().select(created);
        updateAvailableTimes();

        confirmationBox.setVisible(true);
        confirmationBox.setManaged(true);
        confirmationTitleLabel.setText("✔ Επιτυχής Κράτηση Ραντεβού — Κωδικός: " + code);
        confirmationDetailsLabel.setText("Ασθενής: " + patientName + " | Ιατρός: " + doctor
                + " (" + specialty + ") | Ημερομηνία: " + dateStr + " στις " + time);
        reminderBannerLabel.setText(reminder
                ? "🔔 Υπενθύμιση: Θα σταλεί ειδοποίηση πριν το ραντεβού στις " + dateStr + " (" + time + ")."
                : "🔕 Δεν έχει ενεργοποιηθεί αυτόματη υπενθύμιση για αυτό το ραντεβού.");

        feedbackLabel.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        feedbackLabel.setText("Το ραντεβού " + code + " καταχωρήθηκε στη λίστα σας.");
    }

    @FXML
    private void onModifySelected() {
        Appointment selected = appointmentsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού από τη λίστα για τροποποίηση.");
            return;
        }

        LocalDate newDate = datePicker.getValue();
        String newTime = timeComboBox.getValue();
        if (newDate == null || newTime == null) {
            showError("Επιλέξτε νέα ημερομηνία και ώρα από τα πεδία επάνω.");
            return;
        }

        if (newDate.isBefore(LocalDate.now())) {
            showError("Επιλέξτε έγκυρη μελλοντική ημερομηνία για τροποποίηση.");
            return;
        }

        String newDateStr = newDate.toString();
        for (Appointment other : APPOINTMENTS) {
            if (other != selected
                    && "Προσεχές".equals(other.getStatus())
                    && selected.getDoctorName().equals(other.getDoctorName())
                    && newDateStr.equals(other.getDateStr())
                    && newTime.equals(other.getTimeStr())) {
                showError("Ο/Η " + selected.getDoctorName() + " έχει ήδη ραντεβού στις "
                        + newDateStr + " (" + newTime + ").");
                return;
            }
        }

        selected.setDateStr(newDateStr);
        selected.setTimeStr(newTime);
        selected.setStatus("Προσεχές");
        selected.setReminderEnabled(reminderCheckBox.isSelected());
        appointmentsListView.refresh();
        updateAvailableTimes();

        feedbackLabel.setStyle("-fx-text-fill: #0369a1; -fx-font-weight: bold;");
        feedbackLabel.setText("Το ραντεβού " + selected.getCode() + " τροποποιήθηκε για "
                + selected.getDateStr() + " στις " + selected.getTimeStr() + ".");
    }

    @FXML
    private void onCancelSelected() {
        Appointment selected = appointmentsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Επιλέξτε πρώτα ένα ραντεβού από τη λίστα για ακύρωση.");
            return;
        }

        selected.setStatus("Ακυρωμένο");
        selected.setReminderEnabled(false);
        appointmentsListView.refresh();
        updateAvailableTimes();

        feedbackLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        feedbackLabel.setText("Το ραντεβού " + selected.getCode() + " ακυρώθηκε.");
    }

    @FXML
    private void onToggleLargeFont() {
        largeFontEnabled = !largeFontEnabled;
        applyFontSettings();
    }

    private void applyFontSettings() {
        double titleSize = largeFontEnabled ? 28.0 : 22.0;
        double sectionSize = largeFontEnabled ? 20.0 : 16.0;
        double bodySize = largeFontEnabled ? 17.5 : 14.0;
        double controlSize = largeFontEnabled ? 16.5 : 13.5;

        rootPane.setStyle(largeFontEnabled
                ? "-fx-background-color: #f8fafc; -fx-font-size: 16.5px;"
                : "-fx-background-color: #f8fafc; -fx-font-size: 13.5px;");

        headerTitleLabel.setFont(Font.font("System", FontWeight.BOLD, titleSize));
        patientSummaryLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        bookingSectionLabel.setFont(Font.font("System", FontWeight.BOLD, sectionSize));
        listSectionLabel.setFont(Font.font("System", FontWeight.BOLD, sectionSize));

        specialtyLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        doctorLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        if (timeZoneLabel != null) {
            timeZoneLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        }
        timeLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        reminderCheckBox.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        bookButton.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        modifyButton.setFont(Font.font("System", FontWeight.BOLD, controlSize));
        cancelButton.setFont(Font.font("System", FontWeight.BOLD, controlSize));
        backButton.setFont(Font.font("System", FontWeight.BOLD, controlSize));
        largeFontButton.setFont(Font.font("System", FontWeight.BOLD, controlSize));

        confirmationTitleLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        confirmationDetailsLabel.setFont(Font.font(bodySize));
        reminderBannerLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        feedbackLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));

        specialtyComboBox.setStyle("-fx-font-size: " + controlSize + "px;");
        doctorComboBox.setStyle("-fx-font-size: " + controlSize + "px;");
        datePicker.setStyle("-fx-font-size: " + controlSize + "px;");
        timeComboBox.setStyle("-fx-font-size: " + controlSize + "px;");

        updateTimeZoneButtonStyles();
        appointmentsListView.refresh();
        largeFontButton.setText(largeFontEnabled ? "A- Κανονικά Γράμματα" : "A+ Μεγάλα Γράμματα");
    }

    @FXML
    private void onBackToPatientForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page2-view.fxml"));
            Parent root = loader.load();

            Page2Controller controller = loader.getController();
            controller.setLargeFontEnabled(largeFontEnabled);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Πύλη Ασθενούς");
            stage.setScene(new Scene(root, 840, 640));
        } catch (IOException e) {
            showError("Αδυναμία επιστροφής στα στοιχεία ασθενούς.");
        }
    }

    private void showError(String message) {
        feedbackLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        feedbackLabel.setText(message);
    }
}