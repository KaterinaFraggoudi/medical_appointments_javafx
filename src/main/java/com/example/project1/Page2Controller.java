package com.example.project1;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;

public class Page2Controller {

    @FXML private BorderPane rootPane;
    @FXML private Button backButton;
    @FXML private Button largeFontButton;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label nameLabel;
    @FXML private TextField fullNameField;
    @FXML private Label ageLabel;
    @FXML private TextField ageField;
    @FXML private Label occupationLabel;
    @FXML private TextField occupationField;
    @FXML private Label amkaLabel;
    @FXML private TextField amkaField;
    @FXML private Label phoneLabel;
    @FXML private TextField phoneField;
    @FXML private Button continueButton;
    @FXML private Label statusLabel;

    private boolean largeFontEnabled = false;
    private static UserProfile currentPatient;

    public static UserProfile getCurrentPatient() {
        return currentPatient;
    }

    public void setLargeFontEnabled(boolean enabled) {
        this.largeFontEnabled = enabled;
        applyFontSettings();
    }

    @FXML
    public void initialize() {
        if (currentPatient != null) {
            fullNameField.setText(currentPatient.getFullName());
            ageField.setText(String.valueOf(currentPatient.getAge()));
            occupationField.setText(currentPatient.getSpecialtyOrOccupation());
            amkaField.setText(currentPatient.getAmka());
            phoneField.setText(currentPatient.getPhone());
        }
        applyFontSettings();
    }

    @FXML
    private void onToggleLargeFont() {
        largeFontEnabled = !largeFontEnabled;
        applyFontSettings();
    }

    private void applyFontSettings() {
        double titleSize = largeFontEnabled ? 28.0 : 24.0;
        double bodySize = largeFontEnabled ? 17.0 : 14.0;
        double btnSize = largeFontEnabled ? 17.0 : 15.0;

        titleLabel.setFont(Font.font("System", FontWeight.BOLD, titleSize));
        subtitleLabel.setFont(Font.font(bodySize));
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        fullNameField.setFont(Font.font(bodySize));
        ageLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        ageField.setFont(Font.font(bodySize));
        occupationLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        occupationField.setFont(Font.font(bodySize));
        amkaLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        amkaField.setFont(Font.font(bodySize));
        phoneLabel.setFont(Font.font("System", FontWeight.BOLD, bodySize));
        phoneField.setFont(Font.font(bodySize));
        continueButton.setFont(Font.font("System", FontWeight.BOLD, btnSize));
        statusLabel.setFont(Font.font(bodySize));

        largeFontButton.setText(largeFontEnabled ? "A- Κανονικά Γράμματα" : "A+ Μεγάλα Γράμματα");
    }

    @FXML
    private void onContinueToDoctors() {
        String name = fullNameField.getText().trim();
        String ageText = ageField.getText().trim();
        String occupation = occupationField.getText().trim();
        String amka = amkaField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || amka.isEmpty() || phone.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Παρακαλώ συμπληρώστε Ονοματεπώνυμο, Ηλικία, ΑΜΚΑ και Τηλέφωνο.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age > 120) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Παρακαλώ εισάγετε έγκυρη ηλικία (αριθμό από 1 έως 120).");
            return;
        }

        if (!amka.matches("\\d{11}")) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Ο ΑΜΚΑ πρέπει να αποτελείται ακριβώς από 11 ψηφία.");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Παρακαλώ εισάγετε έγκυρο τηλέφωνο (ακριβώς 10 ψηφία).");
            return;
        }

        String finalOccupation = occupation.isEmpty() ? "Ασθενής" : occupation;
        currentPatient = new UserProfile(name, age, amka, phone, finalOccupation, "PATIENT");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page2-appointments-view.fxml"));
            Parent root = loader.load();

            Page2AppointmentsController controller = loader.getController();
            controller.setPatientProfile(currentPatient);
            controller.setLargeFontEnabled(largeFontEnabled);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Κράτηση & Διαχείριση Ραντεβού");
            stage.setScene(new Scene(root, 960, 680));
        } catch (IOException e) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Σφάλμα κατά το άνοιγμα της οθόνης ραντεβού.");
        }
    }

    @FXML
    private void onBackToPage1() {
        currentPatient = null;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page1-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Επιλογή Ρόλου");
            stage.setScene(new Scene(root, 820, 540));
        } catch (IOException e) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Αδυναμία επιστροφής στην αρχική οθόνη.");
        }
    }
}