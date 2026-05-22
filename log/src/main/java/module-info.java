module com.lossantos.login {
    requires javafx.controls;
    requires javafx.graphics;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;
    requires java.prefs;

    opens com.lossantos.login.app to javafx.graphics;

    exports com.lossantos.login.app;
    exports com.lossantos.login.config;
    exports com.lossantos.login.service;
    exports com.lossantos.login.util;
    exports com.lossantos.login.view;
    exports com.lossantos.login.view.components;
}
