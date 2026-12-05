package com.example.project1;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;

public class Page1Controller {

    @FXML private BorderPane rootPane;
    @FXML private Button largeFontButton;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label patientBtnTitle;
    @FXML private Label patientBtnSub;
    @FXML private Label doctorBtnTitle;
    @FXML private Label doctorBtnSub;
    @FXML private Label statusLabel;

    private boolean largeFontEnabled = false;

    @FXML
    private void onToggleLargeFont() {
        largeFontEnabled = !largeFontEnabled;

        double titleSize = largeFontEnabled ? 28.0 : 24.0;
        double bodySize = largeFontEnabled ? 17.0 : 14.0;
        double btnTitleSize = largeFontEnabled ? 21.0 : 18.0;
        double btnSubSize = largeFontEnabled ? 15.0 : 12.0;

        titleLabel.setFont(Font.font("System", FontWeight.BOLD, titleSize));
        subtitleLabel.setFont(Font.font(bodySize));
        statusLabel.setFont(Font.font(bodySize));

        patientBtnTitle.setFont(Font.font("System", FontWeight.BOLD, btnTitleSize));
        patientBtnSub.setFont(Font.font(btnSubSize));
        doctorBtnTitle.setFont(Font.font("System", FontWeight.BOLD, btnTitleSize));
        doctorBtnSub.setFont(Font.font(btnSubSize));
        doctorBtnSub.setText("Διαχείριση ημερήσιου/εβδομαδιαίου προγράμματος");

        largeFontButton.setText(largeFontEnabled ? "A- Κανονικά Γράμματα" : "A+ Μεγάλα Γράμματα");
    }

    @FXML
    private void onPatientLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page2-view.fxml"));
            Parent root = loader.load();

            Page2Controller controller = loader.getController();
            controller.setLargeFontEnabled(largeFontEnabled);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Πύλη Ασθενούς");
            stage.setScene(new Scene(root, 820, 580));
        } catch (IOException e) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Σφάλμα κατά τη φόρτωση της Σελίδας 2.");
        }
    }
    @FXML
    private void onDoctorLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/project1/page3-view.fxml"));
            Parent root = loader.load();

            Page3Controller controller = loader.getController();
            controller.setLargeFontEnabled(largeFontEnabled);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setTitle("Σύστημα Ιατρικών Ραντεβού — Πύλη Ιατρού");
            stage.setScene(new Scene(root, 980, 700));
        } catch (IOException e) {
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            statusLabel.setText("Σφάλμα κατά το άνοιγμα της Σελίδας 3.");
        }
    }
}