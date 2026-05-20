package com.autoservice;

import com.autoservice.dao.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            DatabaseManager.getInstance().initDatabase();
        } catch (Exception e) {
            System.err.println("Eroare la conectarea la baza de date: " + e.getMessage());
            throw e;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/autoservice/view/MainView.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 650);

    
        URL cssUrl = getClass().getResource("/com/autoservice/css/style.css");
        if (cssUrl == null) cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl == null) {
            try { cssUrl = MainApp.class.getModule().getClassLoader().getResource("css/style.css"); } catch(Exception ignored) {}
        }
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

        primaryStage.setTitle("AutoService Manager");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() {
        DatabaseManager.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
