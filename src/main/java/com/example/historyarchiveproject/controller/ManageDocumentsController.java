package com.example.historyarchiveproject.controller;

import com.example.historyarchiveproject.dao.DaoException;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.model.Fonds;
import com.example.historyarchiveproject.service.ArchiveService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ManageDocumentsController {
    @FXML private ListView<Document> documentList;
    @FXML private TextField idField, titleField, eraField, originField, typeField;
    @FXML private ComboBox<Fonds> fondsCombo;
    @FXML private ComboBox<String> conditionCombo;
    @FXML private CheckBox restrictedCheck;
    @FXML private Label statusLabel;

    private final ArchiveService service = new ArchiveService();
    private Archivist archivist;

    @FXML
    private void initialize() {
        conditionCombo.setItems(FXCollections.observableArrayList(
                "good", "fragile", "needs restoration", "restored"));

        documentList.getSelectionModel().selectedItemProperty().addListener((obs, old, doc) -> {
            if (doc != null) fill(doc);
        });
    }

    public void setArchivist(Archivist archivist) {
        this.archivist = archivist;
        refresh();
    }

    /** Reloads fonds and documents from the database (also called when the tab is opened). */
    public void refresh() {
        Document previous = documentList.getSelectionModel().getSelectedItem();
        try {
            fondsCombo.setItems(FXCollections.observableArrayList(service.listFonds()));
            documentList.getItems().setAll(service.listAllDocuments());
            if (previous != null) select(previous.getId());
        } catch (DaoException e) {
            showError("Cannot load data: " + e.getMessage());
        }
    }

    // ---------- events ----------

    @FXML
    private void onNew() {
        documentList.getSelectionModel().clearSelection();
        clearForm();
        statusLabel.setText("");
    }

    @FXML
    private void onAdd() {
        String problem = checkFormat();
        if (problem != null) { showError(problem); return; }
        run(() -> {
            Document d = read();
            service.addDocument(archivist, d);
            refresh();
            select(d.getId());
            showInfo("Document added.");
        });
    }

    @FXML
    private void onUpdate() {
        Document selected = documentList.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a document first."); return; }
        String problem = checkFormat();
        if (problem != null) { showError(problem); return; }
        run(() -> {
            Document d = read();
            d.setId(selected.getId());          // the ID cannot be changed
            service.updateDocument(archivist, d);
            refresh();
            select(d.getId());
            showInfo("Document updated.");
        });
    }

    @FXML
    private void onDelete() {
        Document selected = documentList.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a document first."); return; }
        if (!confirm("Delete \"" + selected.getTitle() + "\"?\n"
                + "Its access requests will also be deleted.")) return;
        run(() -> {
            service.deleteDocument(archivist, selected);
            documentList.getSelectionModel().clearSelection();
            clearForm();
            refresh();
            showInfo("Document deleted.");
        });
    }

    // ---------- helpers ----------
    /** Format check of the form. Returns an error message, or null if the data is valid. */
    private String checkFormat() {
        if (idField.getText().isBlank())      return "ID is required.";
        if (titleField.getText().isBlank())   return "Title is required.";
        if (fondsCombo.getValue() == null)    return "Choose a fonds.";
        if (conditionCombo.getValue() == null) return "Choose the physical condition.";
        if (tooLong(idField, 20))     return "ID is too long (maximum 20 characters).";
        if (tooLong(titleField, 255)) return "Title is too long (maximum 255 characters).";
        if (tooLong(eraField, 50))    return "Era is too long (maximum 50 characters).";
        if (tooLong(originField, 150)) return "Origin is too long (maximum 150 characters).";
        if (tooLong(typeField, 100))  return "Type is too long (maximum 100 characters).";
        return null;
    }

    private boolean tooLong(TextField field, int max) {
        return field.getText().trim().length() > max;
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

    private Document read() {
        Fonds fonds = fondsCombo.getValue();
        return new Document(
                idField.getText().trim(),
                titleField.getText().trim(),
                eraField.getText().trim(),
                originField.getText().trim(),
                typeField.getText().trim(),
                conditionCombo.getValue(),
                fonds == null ? null : fonds.getName(),
                restrictedCheck.isSelected());
    }

    private void fill(Document d) {
        idField.setText(d.getId());
        idField.setDisable(true);               // the ID is the key: not editable
        titleField.setText(d.getTitle());
        eraField.setText(d.getEra());
        originField.setText(d.getOrigin());
        typeField.setText(d.getType());
        conditionCombo.setValue(d.getPhysicalCondition());
        restrictedCheck.setSelected(d.isRestricted());
        fondsCombo.setValue(null);
        for (Fonds f : fondsCombo.getItems()) {
            if (f.getName().equals(d.getFondsName())) fondsCombo.setValue(f);
        }
    }

    private void clearForm() {
        idField.clear();
        idField.setDisable(false);
        titleField.clear();
        eraField.clear();
        originField.clear();
        typeField.clear();
        fondsCombo.setValue(null);
        conditionCombo.setValue(null);
        restrictedCheck.setSelected(false);
    }

    private void select(String id) {
        for (Document d : documentList.getItems()) {
            if (d.getId().equals(id)) {
                documentList.getSelectionModel().select(d);
                documentList.scrollTo(d);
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