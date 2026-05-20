package com.autoservice.controller;

import com.autoservice.MainApp;
import com.autoservice.dao.AutomobileDao;
import com.autoservice.MainApp;
import com.autoservice.dao.ClientDao;
import com.autoservice.model.Automobile;
import com.autoservice.model.Client;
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
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class AutomobileController implements Initializable {

    @FXML private TableView<Automobile> tableView;
    @FXML private TableColumn<Automobile, Integer> colId, colYear;
    @FXML private TableColumn<Automobile, String> colBrand, colModel, colPlate, colClient;
    @FXML private TableColumn<Automobile, Void> colActions;
    @FXML private TextField searchField;
    @FXML private Label countLabel;

    private final AutomobileDao dao = new AutomobileDao();
    private final ClientDao clientDao = new ClientDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBrand.setCellValueFactory(new PropertyValueFactory<>("brand"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colPlate.setCellValueFactory(new PropertyValueFactory<>("plate"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colActions.setCellFactory(col -> new ActionCell());
        loadAll();
    }

    @FXML
    public void loadAll() {
        try {
            List<Automobile> autos = dao.getAll();
            tableView.setItems(FXCollections.observableArrayList(autos));
            countLabel.setText(autos.size() + " automobile");
            searchField.clear();
        } catch (Exception e) {
            showError("Eroare la încărcarea automobilelor: " + e.getMessage());
        }
    }

    @FXML
    public void search() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) { loadAll(); return; }
        try {
            List<Automobile> autos = dao.search(q);
            tableView.setItems(FXCollections.observableArrayList(autos));
            countLabel.setText(autos.size() + " automobile găsite");
        } catch (Exception e) {
            showError("Eroare la căutare: " + e.getMessage());
        }
    }

    @FXML
    public void showAddDialog() {
        showDialog(null);
    }

    private void showDialog(Automobile existing) {
        Dialog<Automobile> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă automobil" : "Editează automobil");

        ButtonType saveBtn = new ButtonType("Salvează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Client selector
        ComboBox<Client> clientCombo = new ComboBox<>();
        try {
            clientCombo.setItems(FXCollections.observableArrayList(clientDao.getAll()));
        } catch (Exception e) {
            showError("Eroare la încărcarea clienților.");
            return;
        }
        if (existing != null) {
            clientCombo.getItems().stream()
                    .filter(c -> c.getId() == existing.getClientId())
                    .findFirst().ifPresent(clientCombo::setValue);
        }

        TextField tfBrand = new TextField(existing != null ? existing.getBrand() : "");
        tfBrand.setPromptText("Toyota");
        TextField tfModel = new TextField(existing != null ? existing.getModel() : "");
        tfModel.setPromptText("Corolla");
        TextField tfYear = new TextField(existing != null ? String.valueOf(existing.getYear()) : "");
        tfYear.setPromptText("2020");
        TextField tfPlate = new TextField(existing != null ? existing.getPlate() : "");
        tfPlate.setPromptText("ABC123");

        grid.add(new Label("Proprietar:"), 0, 0); grid.add(clientCombo, 1, 0);
        grid.add(new Label("Marcă:"), 0, 1);      grid.add(tfBrand, 1, 1);
        grid.add(new Label("Model:"), 0, 2);       grid.add(tfModel, 1, 2);
        grid.add(new Label("An fabricație:"), 0, 3); grid.add(tfYear, 1, 3);
        grid.add(new Label("Nr. înmatriculare:"), 0, 4); grid.add(tfPlate, 1, 4);

        dialog.getDialogPane().setContent(grid);
        java.net.URL dlgCss = getClass().getResource("/com/autoservice/css/style.css");
        if (dlgCss == null) dlgCss = getClass().getResource("/css/style.css");
        if (dlgCss != null) dialog.getDialogPane().getStylesheets().add(dlgCss.toExternalForm());

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    if (clientCombo.getValue() == null)
                        throw new Validator.ValidationException("Selectați proprietarul.");
                    Validator.validateNotEmpty(tfBrand.getText(), "Marcă");
                    Validator.validateNotEmpty(tfModel.getText(), "Model");
                    int year = Validator.validateYear(tfYear.getText());
                    Validator.validateNotEmpty(tfPlate.getText(), "Număr înmatriculare");

                    Automobile a = existing != null ? existing : new Automobile();
                    a.setClientId(clientCombo.getValue().getId());
                    a.setBrand(tfBrand.getText().trim());
                    a.setModel(tfModel.getText().trim());
                    a.setYear(year);
                    a.setPlate(tfPlate.getText().trim().toUpperCase());
                    return a;
                } catch (Validator.ValidationException e) {
                    showError(e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Automobile> result = dialog.showAndWait();
        result.ifPresent(a -> {
            try {
                if (existing == null) dao.insert(a);
                else dao.update(a);
                loadAll();
            } catch (Exception e) {
                showError("Eroare la salvare: " + e.getMessage());
            }
        });
    }

    @FXML
    public void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export CSV"); fc.setInitialFileName("automobile.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(tableView.getScene().getWindow());
        if (file != null) {
            try {
                ExportUtil.exportToCsv(file.getAbsolutePath(),
                        "ID,ClientID,Marca,Model,An,Numar",
                        tableView.getItems());
                showInfo("Export reușit: " + file.getName());
            } catch (Exception e) {
                showError("Eroare la export: " + e.getMessage());
            }
        }
    }

    private void deleteAuto(Automobile a) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Șterge " + a.getBrand() + " " + a.getModel() + " (" + a.getPlate() + ")?");
        confirm.setContentText("Se vor șterge și toate reparațiile asociate.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    dao.delete(a.getId());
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

    private class ActionCell extends TableCell<Automobile, Void> {
        private final Button editBtn = new Button("✏️ Edit");
        private final Button delBtn = new Button("🗑 Șterge");
        private final HBox box = new HBox(5, editBtn, delBtn);

        ActionCell() {
            editBtn.getStyleClass().add("btn-small-edit");
            delBtn.getStyleClass().add("btn-small-del");
            editBtn.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
            delBtn.setOnAction(e -> deleteAuto(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }
}
