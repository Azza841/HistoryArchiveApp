package com.example.historyarchiveproject.controller;

import com.example.historyarchiveproject.ArchiveApp;
import com.example.historyarchiveproject.dao.DaoException;
import com.example.historyarchiveproject.model.Person;
import com.example.historyarchiveproject.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Format check: the controller validates the input BEFORE calling the service
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter your username and password.");
            return;
        }

        // The data is valid, so the service applies the business rule
        try {
            Person user = authService.login(username, password);
            ArchiveApp.showMain(user);
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        } catch (DaoException e) {
            errorLabel.setText("Database error. Is MySQL running?");
            e.printStackTrace();
        }
    }
}