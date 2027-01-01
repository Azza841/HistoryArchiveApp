module com.example.historyarchiveproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports com.example.historyarchiveproject to javafx.graphics, javafx.fxml;

    opens com.example.historyarchiveproject.controller to javafx.fxml;
    opens com.example.historyarchiveproject.model to javafx.base;

    exports com.example.historyarchiveproject.model;
    exports com.example.historyarchiveproject.dao;
    exports com.example.historyarchiveproject.service;
    exports com.example.historyarchiveproject.util;
}