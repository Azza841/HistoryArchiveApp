package com.example.historyarchiveproject.controller;

import com.example.historyarchiveproject.dao.DaoException;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Fonds;
import com.example.historyarchiveproject.service.ArchiveService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ManageFondsController {
    @FXML private ListView<Fonds> fondsList;
    @FXML private TextField nameField, accessField;
    @FXML private TextArea noteArea;
    @FXML private Label statusLabel;

    private final ArchiveService service = new ArchiveService();
    private Archivist archivist;

    @FXML
    private void initialize() {
        fondsList.getSelectionModel().selectedItemProperty().addListener((obs, old, f) -> {
            if (f != null) fill(f);
        });
    }

    public void setArchivist(Archivist archivist) {
        this.archivist = archivist;
        refresh();
    }

    public void refresh() {
        Fonds previous = fondsList.getSelectionModel().getSelectedItem();
        try {
            fondsList.getItems().setAll(service.listFonds());
            if (previous != null) select(previous.getName());
        } catch (DaoException e) {
            showError("Cannot load fonds: " + e.getMessage());
        }
    }

    // ---------- events ----------

    @FXML
    private void onNew() {
        fondsList.getSelectionModel().clearSelection();
        clearForm();
        statusLabel.setText("");
    }

    @FXML
    private void onAdd() {
        String problem = checkFormat();
        if (problem != null) { showError(problem); return; }
        run(() -> {
            Fonds f = read();
            service.addFonds(archivist, f);
            refresh();
            select(f.getName());
            showInfo("Fonds added.");
        });
    }

    @FXML
    private void onUpdate() {
        Fonds selected = fondsList.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a fonds first."); return; }
        String problem = checkFormat();
        if (problem != null) { showError(problem); return; }
        run(() -> {
            Fonds f = read();
            service.updateFonds(archivist, selected.getName(), f);   // the name may change
            refresh();
            select(f.getName());
            showInfo("Fonds updated.");
        });
    }

    @FXML
    private void onDelete() {
        Fonds selected = fondsList.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a fonds first."); return; }
        run(() -> {
            int count = service.listDocuments(selected).size();
            if (!confirm("Delete the fonds \"" + selected.getName() + "\" and its "
                    + count + " document(s)?\nTheir access requests will also be deleted.")) return;
            service.deleteFonds(archivist, selected);
            fondsList.getSelectionModel().clearSelection();
            clearForm();
            refresh();
            showInfo("Fonds deleted.");
        });
    }

    // ---------- helpers ----------

    /** Format check of the form. Returns an error message, or null if the data is valid. */
    private String checkFormat() {
        if (nameField.getText().isBlank()) return "Name is required.";
        if (nameField.getText().trim().length() > 200)
            return "Name is too long (maximum 200 characters).";
        if (accessField.getText().trim().length() > 200)
            return "Access condition is too long (maximum 200 characters).";
        return null;
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (DaoException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private Fonds read() {
        String access = accessField.getText().trim();
        if (access.isEmpty()) access = "Open";          // default value
        return new Fonds(nameField.getText().trim(), noteArea.getText().trim(), access);
    }

    private void fill(Fonds f) {
        nameField.setText(f.getName());
        noteArea.setText(f.getBiographicalNote());
        accessField.setText(f.getAccessCondition());
    }

    private void clearForm() {
        nameField.clear();
        noteArea.clear();
        accessField.clear();
    }

    private void select(String name) {
        for (Fonds f : fondsList.getItems()) {
            if (f.getName().equals(name)) {
                fondsList.getSelectionModel().select(f);
                fondsList.scrollTo(f);
                return;
            }
        }
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showInfo(String m)  { statusLabel.setStyle("-fx-text-fill: green;"); statusLabel.setText(m); }
    private void showError(String m) { statusLabel.setStyle("-fx-text-fill: #b00020;"); statusLabel.setText(m); }
}