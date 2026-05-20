package com.lossantos.workshopmanager.app;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.lossantos.workshopmanager.config.AppTheme;
import com.lossantos.workshopmanager.view.MainWindow;
public class Launcher extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            AppTheme.loadTheme();
            MainWindow mainWindow = new MainWindow();
            Scene scene = new Scene(mainWindow.getRoot(), 1400, 900);
            scene.getStylesheets().add(AppTheme.getCurrentCSS());
            primaryStage.setTitle("Los Santos Customs - Workshop Manager");
            primaryStage.setScene(scene);
            primaryStage.setOnCloseRequest(e -> handleExit());
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void handleExit() {
        System.exit(0);
    }
    public static void main(String[] args) {
        launch(args);
    }
}
