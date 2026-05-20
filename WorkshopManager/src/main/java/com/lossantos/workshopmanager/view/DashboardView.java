package com.lossantos.workshopmanager.view;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
public class DashboardView extends VBox {
    public DashboardView() {
        super(20);
        initializeUI();
    }
    private void initializeUI() {
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #0f1419;");
        Label titleLabel = new Label("Dashboard");
        titleLabel.setFont(Font.font("Arial Black", 32));
        titleLabel.setStyle("-fx-text-fill: #fbbf24; -fx-font-weight: bold;");
        Label subtitleLabel = new Label("Bienvenido a Los Santos Customs");
        subtitleLabel.setStyle("-fx-text-fill: #b8b8b8; -fx-font-size: 14;");
        GridPane cardsGrid = createQuickAccessCards();
        VBox statsBox = createStats();
        this.getChildren().addAll(titleLabel, subtitleLabel, cardsGrid, statsBox);
    }
    private GridPane createQuickAccessCards() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.add(createCard("Clientes", "45", "#3b82f6"), 0, 0);
        grid.add(createCard("Vehículos", "28", "#10b981"), 1, 0);
        grid.add(createCard("Servicios", "12", "#f59e0b"), 2, 0);
        grid.add(createCard("Ingresos", "$5,240", "#7c3aed"), 3, 0);
        return grid;
    }
    private VBox createCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: " + color + "1a; -fx-border-color: " + color + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        card.setPrefHeight(120);
        card.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #b8b8b8; -fx-font-size: 12; -fx-font-weight: bold;");
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", 28));
        valueLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
    private VBox createStats() {
        VBox statsBox = new VBox(15);
        statsBox.setPadding(new Insets(20));
        statsBox.setStyle("-fx-background-color: #16213e; -fx-border-radius: 10; -fx-background-radius: 10;");
        Label statsTitle = new Label("Estadísticas");
        statsTitle.setFont(Font.font("Arial", 18));
        statsTitle.setStyle("-fx-text-fill: #fbbf24; -fx-font-weight: bold;");
        statsBox.getChildren().add(statsTitle);
        return statsBox;
    }
}
