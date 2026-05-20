package com.autoservice.controller;

import com.autoservice.MainApp;
import com.autoservice.dao.ClientDao;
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

public class ClientController implements Initializable {

    @FXML private TableView<Client> tableView;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colName, colPhone, colEmail;
    @FXML private TableColumn<Client, Void> colActions;
    @FXML private TextField searchField;
    @FXML private Label countLabel;

    private final ClientDao dao = new ClientDao();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colActions.setCellFactory(col -> new ActionCell());
        loadAll();
    }

    @FXML
    public void loadAll() {
        try {
            List<Client> clients = dao.getAll();
            tableView.setItems(FXCollections.observableArrayList(clients));
            countLabel.setText(clients.size() + " clienți");
            searchField.clear();
        } catch (Exception e) {
            showError("Eroare la încărcarea clienților: " + e.getMessage());
        }
    }

    @FXML
    public void search() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) { loadAll(); return; }
        try {
            List<Client> clients = dao.search(q);
            tableView.setItems(FXCollections.observableArrayList(clients));
            countLabel.setText(clients.size() + " clienți găsiți");
        } catch (Exception e) {
            showError("Eroare la căutare: " + e.getMessage());
        }
    }

    @FXML
    public void showAddDialog() {
        showDialog(null);
    }

    private void showDialog(Client existing) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Adaugă client" : "Editează client");

        ButtonType saveBtn = new ButtonType("Salvează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField tfName = new TextField(existing != null ? existing.getName() : "");
        tfName.setPromptText("Ion Popescu");
        TextField tfPhone = new TextField(existing != null ? existing.getPhone() : "");
        tfPhone.setPromptText("069123456");
        TextField tfEmail = new TextField(existing != null ? existing.getEmail() : "");
        tfEmail.setPromptText("ion@mail.com");

        grid.add(new Label("Nume:"), 0, 0); grid.add(tfName, 1, 0);
        grid.add(new Label("Telefon:"), 0, 1); grid.add(tfPhone, 1, 1);
        grid.add(new Label("Email:"), 0, 2); grid.add(tfEmail, 1, 2);

        dialog.getDialogPane().setContent(grid);
        java.net.URL dlgCss = getClass().getResource("/com/autoservice/css/style.css");
        if (dlgCss == null) dlgCss = getClass().getResource("/css/style.css");
        if (dlgCss != null) dialog.getDialogPane().getStylesheets().add(dlgCss.toExternalForm());

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    Validator.validateNotEmpty(tfName.getText(), "Nume");
                    Validator.validatePhone(tfPhone.getText());
                    Validator.validateEmail(tfEmail.getText());
                    Client c = existing != null ? existing : new Client();
                    c.setName(tfName.getText().trim());
                    c.setPhone(tfPhone.getText().trim());
                    c.setEmail(tfEmail.getText().trim());
                    return c;
                } catch (Validator.ValidationException e) {
                    showError(e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Client> result = dialog.showAndWait();
        result.ifPresent(c -> {
            try {
                if (existing == null) dao.insert(c);
                else dao.update(c);
                loadAll();
            } catch (Exception e) {
                showError("Eroare la salvare: " + e.getMessage());
            }
        });
    }

    @FXML
    public void exportCsv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export CSV"); fc.setInitialFileName("clienti.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(tableView.getScene().getWindow());
        if (file != null) {
            try {
                ExportUtil.exportToCsv(file.getAbsolutePath(),
                        "ID,Nume,Telefon,Email",
                        tableView.getItems());
                showInfo("Export reușit: " + file.getName());
            } catch (Exception e) {
                showError("Eroare la export: " + e.getMessage());
            }
        }
    }

    private void deleteClient(Client c) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Șterge clientul: " + c.getName() + "?");
        confirm.setContentText("Această acțiune va șterge și toate automobilele și reparațiile asociate.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    dao.delete(c.getId());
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

    // Inner class for action buttons in table
    private class ActionCell extends TableCell<Client, Void> {
        private final Button editBtn = new Button("✏️ Edit");
        private final Button delBtn = new Button("🗑 Șterge");
        private final HBox box = new HBox(5, editBtn, delBtn);

        ActionCell() {
            editBtn.getStyleClass().add("btn-small-edit");
            delBtn.getStyleClass().add("btn-small-del");
            editBtn.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
            delBtn.setOnAction(e -> deleteClient(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }
}
