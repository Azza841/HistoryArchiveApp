package com.example.historyarchiveproject.controller;

import com.example.historyarchiveproject.dao.DaoException;
import com.example.historyarchiveproject.model.AccessRequest;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Person;
import com.example.historyarchiveproject.model.Researcher;
import com.example.historyarchiveproject.service.RequestService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;

import java.util.List;

public class RequestsController {
    @FXML private CheckBox pendingOnly;
    @FXML private ListView<AccessRequest> requestList;
    @FXML private Label requesterNameLabel;
    @FXML private Label institutionLabel;
    @FXML private Label requestDocumentLabel;
    @FXML private Label requestFondsLabel;
    @FXML private Label requestDateLabel;
    @FXML private Label durationLabel;
    @FXML private Label statusLabel;
    @FXML private Label accessUntilLabel;
    @FXML private Label restorationNoteLabel;
    @FXML private Label feedbackLabel;
    @FXML private HBox decisionButtons;
    @FXML private Button approveButton;
    @FXML private Button denyButton;

    private final RequestService service = new RequestService();
    private Person currentUser;

    @FXML
    private void initialize() {
        requestList.getSelectionModel().selectedItemProperty().addListener((obs, old, req) -> {
            if (req == null) {
                clearDetails();
                setDecisionDisabled(true);
                return;
            }
            showRequest(req);
            // Pending request on a document under restoration: decision on hold
            boolean onHold = req.isPending() && req.getDocument().isUnderRestoration();
            setDecisionDisabled(!req.isPending() || onHold);
            showInfo(onHold ? "This document is under restoration: approval and denial are blocked." : "");
        });
        setDecisionDisabled(true);
    }

    /** Called by MainController right after the view is loaded. */
    public void setUser(Person user) {
        this.currentUser = user;
        boolean archivist = user instanceof Archivist;
        pendingOnly.setVisible(archivist);
        pendingOnly.setManaged(archivist);
        decisionButtons.setVisible(archivist);
        decisionButtons.setManaged(archivist);
        refresh();
    }

    /** Reloads the list from the database (also called when the tab is opened). */
    public void refresh() {
        try {
            List<AccessRequest> list = (currentUser instanceof Archivist)
                    ? service.listAll(pendingOnly.isSelected())
                    : service.listFor((Researcher) currentUser);
            requestList.getItems().setAll(list);
        } catch (DaoException e) {
            showError("Cannot load requests: " + e.getMessage());
        }
    }

    @FXML private void onFilter() { refresh(); }

    @FXML private void onApprove() { decide(true); }
    @FXML private void onDeny()    { decide(false); }

    private void decide(boolean approve) {
        // Format check
        AccessRequest selected = requestList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a request first.");
            return;
        }
        try {
            Archivist archivist = (Archivist) currentUser;
            AccessRequest updated = approve
                    ? service.approve(archivist, selected)
                    : service.deny(archivist, selected);
            refresh();
            showRequest(updated);
            showInfo(approve ? "Request approved." : "Request denied.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (DaoException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void setDecisionDisabled(boolean disabled) {
        approveButton.setDisable(disabled);
        denyButton.setDisable(disabled);
    }

    private void showRequest(AccessRequest r) {
        requesterNameLabel.setText(r.getRequester().getName());
        institutionLabel.setText(r.getRequester().getInstitution());
        requestDocumentLabel.setText(r.getDocument().getTitle());
        requestFondsLabel.setText(r.getDocument().getFondsName());
        requestDateLabel.setText(r.getRequestDate().toString());
        durationLabel.setText(r.getDurationDays() + " days");
        statusLabel.setText(r.getStatus());

        if (r.getStatus().equals("approved")) {
            accessUntilLabel.setText(r.getEndDate().toString());
        } else {
            accessUntilLabel.setText("-");
        }

        if (r.isPending() && r.getDocument().isUnderRestoration()) {
            restorationNoteLabel.setText(
                    "This document is under restoration, so approval and denial are blocked.");
        } else {
            restorationNoteLabel.setText("");
        }
    }

    private void clearDetails() {
        requesterNameLabel.setText("-");
        institutionLabel.setText("-");
        requestDocumentLabel.setText("Select a request");
        requestFondsLabel.setText("-");
        requestDateLabel.setText("-");
        durationLabel.setText("-");
        statusLabel.setText("-");
        accessUntilLabel.setText("-");
        restorationNoteLabel.setText("");
    }

    private void showInfo(String m)  { feedbackLabel.setStyle("-fx-text-fill: green;"); feedbackLabel.setText(m); }
    private void showError(String m) { feedbackLabel.setStyle("-fx-text-fill: #b00020;"); feedbackLabel.setText(m); }
}