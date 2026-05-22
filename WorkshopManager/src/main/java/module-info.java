module com.lossantos.workshopmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires java.net.http;
    requires java.prefs;

    opens com.lossantos.workshopmanager.app to javafx.graphics, javafx.fxml;
    // Jackson necesita reflexion sobre los records del modelo
    opens com.lossantos.workshopmanager.model to com.fasterxml.jackson.databind;

    exports com.lossantos.workshopmanager.app;
    exports com.lossantos.workshopmanager.config;
    exports com.lossantos.workshopmanager.model;
    exports com.lossantos.workshopmanager.service;
    exports com.lossantos.workshopmanager.util;
    exports com.lossantos.workshopmanager.view;
    exports com.lossantos.workshopmanager.view.components;
    exports com.lossantos.workshopmanager.view.forms;
}
