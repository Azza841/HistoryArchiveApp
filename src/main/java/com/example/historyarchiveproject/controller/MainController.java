package com.example.historyarchiveproject.controller;

import com.example.historyarchiveproject.ArchiveApp;
import com.example.historyarchiveproject.dao.DaoException;
import com.example.historyarchiveproject.model.Conservator;
import com.example.historyarchiveproject.model.Document;
import com.example.historyarchiveproject.model.Fonds;
import com.example.historyarchiveproject.model.Person;
import com.example.historyarchiveproject.service.ArchiveService;
import com.example.historyarchiveproject.model.Archivist;
import com.example.historyarchiveproject.model.Researcher;
import com.example.historyarchiveproject.service.RequestService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public class MainController {
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private TextField searchField;
    @FXML private ListView<Fonds> fondsList;
    @FXML private ListView<Document> documentList;
    @FXML private Label listHeader;
    @FXML private Label fondsNameLabel;
    @FXML private Label fondsAccessLabel;
    @FXML private Label fondsNoteLabel;
    @FXML private Label documentTitleLabel;
    @FXML private Label documentIdLabel;
    @FXML private Label documentEraLabel;
    @FXML private Label documentOriginLabel;
    @FXML private Label documentTypeLabel;
    @FXML private Label documentConditionLabel;
    @FXML private Label documentRestrictedLabel;
    @FXML private Label documentFondsFieldLabel;
    @FXML private Label documentFondsLabel;
    @FXML private Label statusLabel;
    @FXML private HBox conservatorButtons;
    @FXML private TabPane tabs;
    @FXML private HBox researcherButtons;
    @FXML private Spinner<Integer> durationSpinner;
    @FXML private Tab documentsTab;

    private final RequestService requestService = new RequestService();
    private final ArchiveService archiveService = new ArchiveService();
    private Person currentUser;
    private boolean showingSearchResults;


    @FXML
    private void initialize() {
        // a fonds is selected -> show its documents
        fondsList.getSelectionModel().selectedItemProperty().addListener((obs, old, fonds) -> {
            if (fonds != null) {
                showingSearchResults = false;
                setDocumentFondsVisible(false);
                showFonds(fonds);
            }
        });

        // a document is selected -> show its details
        documentList.getSelectionModel().selectedItemProperty().addListener((obs, old, doc) -> {
            if (doc != null) {
                setDocumentFondsVisible(showingSearchResults);
                showDocument(doc);
            }
            else clearDocumentDetails();
        });

        reloadFonds();

        // coming back from a management tab: show the changes
        documentsTab.setOnSelectionChanged(e -> {
            if (documentsTab.isSelected()) reloadFonds();
        });
    }

    private void reloadFonds() {
        Fonds current = fondsList.getSelectionModel().getSelectedItem();
        String previousName = current == null ? null : current.getName();
        try {
            fondsList.getItems().setAll(archiveService.listFonds());
        } catch (DaoException e) {
            showError("Cannot load fonds: " + e.getMessage());
            return;
        }
        if (fondsList.getItems().isEmpty()) {
            documentList.getItems().clear();
            listHeader.setText("No fonds yet.");
            return;
        }
        for (Fonds f : fondsList.getItems()) {
            if (f.getName().equals(previousName)) {
                fondsList.getSelectionModel().select(f);
                return;
            }
        }
        fondsList.getSelectionModel().selectFirst();
    }

    /** Called by ArchiveApp right after the view is loaded. */
    public void setUser(Person user) {
        this.currentUser = user;
        welcomeLabel.setText("Logged in as " + user.getName());
        roleLabel.setText(user.getRole());

        String role = user.getRole();
        setVisibleAndManaged(conservatorButtons, role.equals("Conservator"));
        setVisibleAndManaged(researcherButtons, role.equals("Researcher"));

        if (role.equals("Researcher")) addRequestsTab("My requests", user);

        if (role.equals("Archivist")) {
            addRequestsTab("Requests", user);
            addManageTabs((Archivist) user);
        }
    }

    private void setVisibleAndManaged(HBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    private void addRequestsTab(String title, Person user) {
        try {
            FXMLLoader loader = new FXMLLoader(ArchiveApp.class.getResource("requests-view.fxml"));
            Tab tab = new Tab(title, loader.load());
            tab.setClosable(false);
            RequestsController controller = loader.getController();
            controller.setUser(user);
            // reload the list each time the tab is opened, so new requests appear
            tab.setOnSelectionChanged(e -> { if (tab.isSelected()) controller.refresh(); });
            tabs.getTabs().add(tab);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void addManageTabs(Archivist archivist) {
        try {
            FXMLLoader docLoader = new FXMLLoader(ArchiveApp.class.getResource("manage-documents-view.fxml"));
            Tab docTab = new Tab("Manage documents", docLoader.load());
            docTab.setClosable(false);
            ManageDocumentsController docController = docLoader.getController();
            docController.setArchivist(archivist);
            docTab.setOnSelectionChanged(e -> { if (docTab.isSelected()) docController.refresh(); });

            FXMLLoader fondsLoader = new FXMLLoader(ArchiveApp.class.getResource("manage-fonds-view.fxml"));
            Tab fondsTab = new Tab("Manage fonds", fondsLoader.load());
            fondsTab.setClosable(false);
            ManageFondsController fondsController = fondsLoader.getController();
            fondsController.setArchivist(archivist);
            fondsTab.setOnSelectionChanged(e -> { if (fondsTab.isSelected()) fondsController.refresh(); });

            tabs.getTabs().addAll(docTab, fondsTab);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    // ---------- events ----------

    @FXML
    private void onSearch() {
        // Format check
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showError("Type a keyword to search.");
            return;
        }
        try {
            List<Document> results = archiveService.search(keyword);
            showingSearchResults = true;
            fondsList.getSelectionModel().clearSelection();
            setDocumentFondsVisible(true);
            documentList.getItems().setAll(results);
            listHeader.setText("Search results for \"" + keyword + "\": "
                    + results.size() + " found in all fonds");
            clearFondsDetails();
            clearDocumentDetails();
            statusLabel.setText("");
        } catch (DaoException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void onNeedsRestoration() { changeCondition("needs restoration", "flagged for restoration."); }

    @FXML
    private void onRestored() { changeCondition("restored", "marked as restored."); }

    @FXML
    private void onLogout() { ArchiveApp.showLogin(); }
    @FXML
    private void onRequestAccess() {
        // Format checks
        Document selected = documentList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a document first.");
            return;
        }
        Integer days = durationSpinner.getValue();
        if (days == null || days <= 0) {
            showError("Duration must be at least 1 day.");
            return;
        }
        try {
            requestService.submit((Researcher) currentUser, selected, days);
            showInfo("Request sent for \"" + selected.getTitle() + "\" (" + days + " days).");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (DaoException e) {
            showError("Database error: " + e.getMessage());
        }
    }
    // ---------- helpers ----------

    private void changeCondition(String newCondition, String message) {
        // Format check
        Document selected = documentList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a document first.");
            return;
        }
        try {
            archiveService.assessCondition((Conservator) currentUser, selected, newCondition);
            showDocument(selected);
            documentList.refresh();
            showInfo("\"" + selected.getTitle() + "\" " + message);
        } catch (DaoException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void showFonds(Fonds fonds) {
        try {
            documentList.getItems().setAll(archiveService.listDocuments(fonds));
            listHeader.setText(fonds.getName() + " documents");
            fondsNameLabel.setText(fonds.getName());
            fondsAccessLabel.setText(fonds.getAccessCondition());
            fondsNoteLabel.setText(
                    fonds.getBiographicalNote() == null || fonds.getBiographicalNote().isBlank()
                            ? "No biographical note."
                            : fonds.getBiographicalNote());
            clearDocumentDetails();
            statusLabel.setText("");
        } catch (DaoException e) {
            showError("Cannot load documents: " + e.getMessage());
        }
    }

    private void showDocument(Document d) {
        documentTitleLabel.setText(d.getTitle());
        documentIdLabel.setText(d.getId());
        documentEraLabel.setText(d.getEra());
        documentOriginLabel.setText(d.getOrigin());
        documentTypeLabel.setText(d.getType());
        documentConditionLabel.setText(d.getPhysicalCondition());
        documentRestrictedLabel.setText(d.isRestricted() ? "Yes" : "No");
        documentFondsLabel.setText(d.getFondsName());
    }

    private void clearFondsDetails() {
        fondsNameLabel.setText("-");
        fondsAccessLabel.setText("-");
        fondsNoteLabel.setText("Select a fonds to see its details.");
    }

    private void clearDocumentDetails() {
        documentTitleLabel.setText("Select a document");
        documentIdLabel.setText("-");
        documentEraLabel.setText("-");
        documentOriginLabel.setText("-");
        documentTypeLabel.setText("-");
        documentConditionLabel.setText("-");
        documentRestrictedLabel.setText("-");
        documentFondsLabel.setText("-");
    }

    private void setDocumentFondsVisible(boolean visible) {
        documentFondsFieldLabel.setVisible(visible);
        documentFondsFieldLabel.setManaged(visible);
        documentFondsLabel.setVisible(visible);
        documentFondsLabel.setManaged(visible);
    }

    private void showInfo(String m)  { statusLabel.setStyle("-fx-text-fill: green;"); statusLabel.setText(m); }
    private void showError(String m) { statusLabel.setStyle("-fx-text-fill: #b00020;"); statusLabel.setText(m); }
}