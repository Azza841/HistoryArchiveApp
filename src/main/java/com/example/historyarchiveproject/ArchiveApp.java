package com.example.historyarchiveproject;

import com.example.historyarchiveproject.controller.MainController;
import com.example.historyarchiveproject.model.Person;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ArchiveApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        showLogin();
        stage.show();
    }

    public static void showLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(ArchiveApp.class.getResource("login-view.fxml"));
            setScene(new Scene(loader.load(), 350, 320), "Log in");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void showMain(Person user) {
        try {
            FXMLLoader loader = new FXMLLoader(ArchiveApp.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(), 950, 550);
            loader.<MainController>getController().setUser(user);
            setScene(scene, "History Archive");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void setScene(Scene scene, String title) {
        scene.getStylesheets().add(ArchiveApp.class.getResource("styles.css").toExternalForm());
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}