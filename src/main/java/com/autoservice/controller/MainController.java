package com.autoservice.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label statusLabel;
    @FXML private Button btnClients, btnAutos, btnRepairs, btnReports;

    private Button activeBtn;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showClients();
    }

    @FXML
    public void showClients() {
        loadView("/com/autoservice/view/ClientView.fxml");
        setActive(btnClients);
        statusLabel.setText("Secțiunea: Clienți");
    }

    @FXML
    public void showAutos() {
        loadView("/com/autoservice/view/AutomobileView.fxml");
        setActive(btnAutos);
        statusLabel.setText("Secțiunea: Automobile");
    }

    @FXML
    public void showRepairs() {
        loadView("/com/autoservice/view/RepairView.fxml");
        setActive(btnRepairs);
        statusLabel.setText("Secțiunea: Reparații");
    }

    @FXML
    public void showReports() {
        loadView("/com/autoservice/view/ReportView.fxml");
        setActive(btnReports);
        statusLabel.setText("Secțiunea: Rapoarte");
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            statusLabel.setText("Eroare la încărcarea secțiunii: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setActive(Button btn) {
        if (activeBtn != null) {
            activeBtn.getStyleClass().remove("nav-active");
        }
        btn.getStyleClass().add("nav-active");
        activeBtn = btn;
    }
}
