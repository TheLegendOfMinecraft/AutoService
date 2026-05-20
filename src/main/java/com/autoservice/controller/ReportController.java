package com.autoservice.controller;

import com.autoservice.dao.RepairDao;
import com.autoservice.model.Repair;
import com.autoservice.util.ExportUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class ReportController implements Initializable {

    @FXML private TableView<Object[]> tableReport1;
    @FXML private TableColumn<Object[], String> r1ColClient;
    @FXML private TableColumn<Object[], Integer> r1ColCount;
    @FXML private TableColumn<Object[], Double> r1ColTotal;

    @FXML private TableView<Repair> tableReport2;
    @FXML private TableColumn<Repair, String> r2ColClient, r2ColAuto, r2ColDesc, r2ColStatus, r2ColDate;

    @FXML private HBox statsBox;

    private final RepairDao dao = new RepairDao();
    private List<Object[]> report1Data;
    private List<Repair> report2Data;
    private Object[] statsData;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        r1ColClient.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty((String) cd.getValue()[0]));
        r1ColCount.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>((Integer) cd.getValue()[1]));
        r1ColTotal.setCellValueFactory(cd -> new javafx.beans.property.SimpleObjectProperty<>((Double) cd.getValue()[2]));

        r2ColClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        r2ColAuto.setCellValueFactory(new PropertyValueFactory<>("automobileInfo"));
        r2ColDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        r2ColStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        r2ColDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        genReport1(); genReport2(); genReport3();
    }

    @FXML
    public void genReport1() {
        try {
            report1Data = dao.getRevenueByClient();
            tableReport1.setItems(FXCollections.observableArrayList(report1Data));
        } catch (Exception e) {
            showError("Eroare raport 1: " + e.getMessage());
        }
    }

    @FXML
    public void genReport2() {
        try {
            report2Data = dao.getActiveRepairs();
            tableReport2.setItems(FXCollections.observableArrayList(report2Data));
        } catch (Exception e) {
            showError("Eroare raport 2: " + e.getMessage());
        }
    }

    @FXML
    public void genReport3() {
        try {
            statsData = dao.getStats();
            statsBox.getChildren().clear();
            String[] labels = {"Total reparații", "Finalizate", "În lucru", "În așteptare", "Venituri (MDL)"};
            String[] colors = {"#3498db", "#2ecc71", "#f39c12", "#e74c3c", "#9b59b6"};
            for (int i = 0; i < labels.length; i++) {
                String val = i == 4 ? String.format("%.2f", statsData[i]) : statsData[i].toString();
                VBox card = createStatCard(labels[i], val, colors[i]);
                statsBox.getChildren().add(card);
            }
        } catch (Exception e) {
            showError("Eroare raport 3: " + e.getMessage());
        }
    }

    private VBox createStatCard(String label, String value, String color) {
        VBox card = new VBox(4);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 8; -fx-padding: 12 18;");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        card.getChildren().addAll(val, lbl);
        return card;
    }

    @FXML
    public void exportReport1Txt() {
        if (report1Data == null || report1Data.isEmpty()) { showError("Generați raportul mai întâi."); return; }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("raport_venituri.txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("TXT", "*.txt"));
        File file = fc.showSaveDialog(tableReport1.getScene().getWindow());
        if (file != null) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("=".repeat(60)).append("\n");
                sb.append("  RAPORT VENITURI PER CLIENT\n");
                sb.append("  Generat: ").append(LocalDate.now()).append("\n");
                sb.append("=".repeat(60)).append("\n");
                sb.append(String.format("%-30s %10s %15s%n", "CLIENT", "REPARATII", "TOTAL (MDL)"));
                sb.append("-".repeat(60)).append("\n");
                double grandTotal = 0;
                for (Object[] row : report1Data) {
                    sb.append(String.format("%-30s %10d %15.2f%n", row[0], row[1], row[2]));
                    grandTotal += (double) row[2];
                }
                sb.append("=".repeat(60)).append("\n");
                sb.append(String.format("%-30s %10s %15.2f%n", "TOTAL GENERAL", "", grandTotal));
                ExportUtil.exportReportTxt(file.getAbsolutePath(), sb.toString());
                showInfo("Export reușit!");
            } catch (Exception e) { showError("Eroare export: " + e.getMessage()); }
        }
    }

    @FXML
    public void exportReport1Csv() {
        if (report1Data == null || report1Data.isEmpty()) { showError("Generați raportul mai întâi."); return; }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("raport_venituri.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(tableReport1.getScene().getWindow());
        if (file != null) {
            try {
                StringBuilder sb = new StringBuilder("Client,NrReparatii,Total\n");
                for (Object[] row : report1Data) {
                    sb.append(row[0]).append(",").append(row[1]).append(",").append(row[2]).append("\n");
                }
                ExportUtil.exportReportTxt(file.getAbsolutePath(), sb.toString());
                showInfo("Export reușit!");
            } catch (Exception e) { showError("Eroare export: " + e.getMessage()); }
        }
    }

    @FXML
    public void exportReport2Txt() {
        if (report2Data == null || report2Data.isEmpty()) { showError("Generați raportul mai întâi."); return; }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("raport_active.txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("TXT", "*.txt"));
        File file = fc.showSaveDialog(tableReport2.getScene().getWindow());
        if (file != null) {
            try {
                ExportUtil.exportToTxt(file.getAbsolutePath(),
                        "REPARATII ACTIVE - " + LocalDate.now(),
                        String.format("%-5s %-20s %-25s %-15s %10s  %s", "ID", "AUTOMOBIL", "DESCRIERE", "STATUS", "PRET", "DATA"),
                        report2Data);
                showInfo("Export reușit!");
            } catch (Exception e) { showError("Eroare export: " + e.getMessage()); }
        }
    }

    @FXML
    public void exportReport3Txt() {
        if (statsData == null) { showError("Generați raportul mai întâi."); return; }
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("raport_statistici.txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("TXT", "*.txt"));
        File file = fc.showSaveDialog(statsBox.getScene().getWindow());
        if (file != null) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("=".repeat(50)).append("\n");
                sb.append("  STATISTICI GENERALE - ").append(LocalDate.now()).append("\n");
                sb.append("=".repeat(50)).append("\n");
                sb.append("Total reparatii:       ").append(statsData[0]).append("\n");
                sb.append("Finalizate:            ").append(statsData[1]).append("\n");
                sb.append("In lucru:              ").append(statsData[2]).append("\n");
                sb.append("In asteptare:          ").append(statsData[3]).append("\n");
                sb.append("Venituri totale (MDL): ").append(String.format("%.2f", statsData[4])).append("\n");
                sb.append("=".repeat(50)).append("\n");
                ExportUtil.exportReportTxt(file.getAbsolutePath(), sb.toString());
                showInfo("Export reușit!");
            } catch (Exception e) { showError("Eroare export: " + e.getMessage()); }
        }
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
