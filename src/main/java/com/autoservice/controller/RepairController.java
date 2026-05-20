package com.autoservice.controller;

import com.autoservice.MainApp;
import com.autoservice.dao.AutomobileDao;
import com.autoservice.MainApp;
import com.autoservice.dao.RepairDao;
import com.autoservice.model.Automobile;
import com.autoservice.model.Repair;
import com.autoservice.model.RepairStatus;
import com.autoservice.util.ExportUtil;
import com.autoservice.util.Validator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class RepairController implements Initializable {

    @FXML private TableView<Repair> tableView;
    @FXML private TableColumn<Repair, Integer> colId;
    @FXML private TableColumn<Repair, String> colAuto, colClient, colDesc, colStatus, colDate;
    @FXML private TableColumn<Repair, Double> colPrice;
    @FXML private TableColumn<Repair, Void> colActions;
    @FXML private TextField searchField;
    @FXML private ComboBox<RepairStatus> statusFilter;
    @FXML private Label countLabel;

    private final RepairDao dao = new RepairDao();
    private final AutomobileDao autoDao = new AutomobileDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAuto.setCellValueFactory(new PropertyValueFactory<>("automobileInfo"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colActions.setCellFactory(col -> new ActionCell());

        statusFilter.getItems().add(null); // "toate"
        statusFilter.getItems().addAll(RepairStatus.values());
        statusFilter.setConverter(new javafx.util.StringConverter<>() {
            public String toString(RepairStatus s) { return s == null ? "Toate" : s.getDisplayName(); }
            public RepairStatus fromString(String s) { return null; }
        });

        loadAll();
    }

    @FXML
    public void loadAll() {
        try {
            List<Repair> repairs = dao.getAll();
            tableView.setItems(FXCollections.observableArrayList(repairs));
            countLabel.setText(repairs.size() + " reparații");
            searchField.clear();
            statusFilter.setValue(null);
        } catch (Exception e) {
            showError("Eroare la încărcare: " + e.getMessage());
        }
    }

    @FXML
    public void search() {
        try {
            List<Repair> repairs = dao.search(searchField.getText().trim(), statusFilter.getValue());
            tableView.setItems(FXCollections.observableArrayList(repairs));
            countLabel.setText(repairs.size() + " reparații găsite");
        } catch (Exception e) {
            showError("Eroare la căutare: " + e.getMessage());
        }
    }

    @FXML
    public void showAddDialog() {
        showDialog(null);
    }

    private void showDialog(Repair existing) {
        Dialog<Repair> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă reparație" : "Editează reparație");

        ButtonType saveBtn = new ButtonType("Salvează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<Automobile> autoCombo = new ComboBox<>();
        try {
            autoCombo.setItems(FXCollections.observableArrayList(autoDao.getAll()));
        } catch (Exception e) {
            showError("Eroare la încărcarea automobilelor.");
            return;
        }
        if (existing != null) {
            autoCombo.getItems().stream()
                    .filter(a -> a.getId() == existing.getAutomobileId())
                    .findFirst().ifPresent(autoCombo::setValue);
        }

        TextArea tfDesc = new TextArea(existing != null ? existing.getDescription() : "");
        tfDesc.setPromptText("Descrieți lucrările efectuate...");
        tfDesc.setPrefRowCount(2);

        ComboBox<RepairStatus> statusCombo = new ComboBox<>(FXCollections.observableArrayList(RepairStatus.values()));
        statusCombo.setValue(existing != null ? existing.getStatus() : RepairStatus.PENDING);

        TextField tfPrice = new TextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        tfPrice.setPromptText("0.00");

        DatePicker datePicker = new DatePicker(existing != null ? existing.getDate() : LocalDate.now());

        grid.add(new Label("Automobil:"), 0, 0);   grid.add(autoCombo, 1, 0);
        grid.add(new Label("Descriere:"), 0, 1);   grid.add(tfDesc, 1, 1);
        grid.add(new Label("Status:"), 0, 2);       grid.add(statusCombo, 1, 2);
        grid.add(new Label("Preț (MDL):"), 0, 3);  grid.add(tfPrice, 1, 3);
        grid.add(new Label("Data:"), 0, 4);         grid.add(datePicker, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(420);
        java.net.URL dlgCss = getClass().getResource("/com/autoservice/css/style.css");
        if (dlgCss == null) dlgCss = getClass().getResource("/css/style.css");
        if (dlgCss != null) dialog.getDialogPane().getStylesheets().add(dlgCss.toExternalForm());

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    if (autoCombo.getValue() == null)
                        throw new Validator.ValidationException("Selectați automobilul.");
                    Validator.validateNotEmpty(tfDesc.getText(), "Descriere");
                    if (statusCombo.getValue() == null)
                        throw new Validator.ValidationException("Selectați statusul.");
                    double price = Validator.validatePrice(tfPrice.getText());
                    if (datePicker.getValue() == null)
                        throw new Validator.ValidationException("Selectați data.");

                    Repair r = existing != null ? existing : new Repair();
                    r.setAutomobileId(autoCombo.getValue().getId());
                    r.setDescription(tfDesc.getText().trim());
                    r.setStatus(statusCombo.getValue());
                    r.setPrice(price);
                    r.setDate(datePicker.getValue());
                    return r;
                } catch (Validator.ValidationException e) {
                    showError(e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Repair> result = dialog.showAndWait();
        result.ifPresent(r -> {
            try {
                if (existing == null) dao.insert(r);
                else dao.update(r);
                loadAll();
            } catch (Exception e) {
                showError("Eroare la salvare: " + e.getMessage());
            }
        });
    }

    @FXML
    public void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export CSV"); fc.setInitialFileName("reparatii.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(tableView.getScene().getWindow());
        if (file != null) {
            try {
                ExportUtil.exportToCsv(file.getAbsolutePath(),
                        "ID,AutomobilID,Descriere,Status,Pret,Data",
                        tableView.getItems());
                showInfo("Export reușit: " + file.getName());
            } catch (Exception e) {
                showError("Eroare la export: " + e.getMessage());
            }
        }
    }

    private void deleteRepair(Repair r) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Șterge reparația: " + r.getDescription() + "?");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    dao.delete(r.getId());
                    loadAll();
                } catch (Exception e) {
                    showError("Eroare la ștergere: " + e.getMessage());
                }
            }
        });
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }

    private class ActionCell extends TableCell<Repair, Void> {
        private final Button editBtn = new Button("✏️");
        private final Button delBtn = new Button("🗑");
        private final HBox box = new HBox(5, editBtn, delBtn);

        ActionCell() {
            editBtn.getStyleClass().add("btn-small-edit");
            delBtn.getStyleClass().add("btn-small-del");
            editBtn.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
            delBtn.setOnAction(e -> deleteRepair(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }
}
