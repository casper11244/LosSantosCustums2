module com.lossantos.login {
    requires javafx.controls;
    requires javafx.graphics;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;
    requires java.prefs;

    opens com.lossantos.login.app to javafx.graphics;

    // Abre el paquete de recursos para que la hoja de estilos (login.css)
    // sea accesible desde dentro del modulo. Sin este "opens", la llamada
    // getClass().getResource("/com/lossantos/login/styles/login.css")
    // devuelve null al ejecutar la app en modo modular.
    opens com.lossantos.login.styles;

    exports com.lossantos.login.app;
    exports com.lossantos.login.config;
    exports com.lossantos.login.service;
    exports com.lossantos.login.util;
    exports com.lossantos.login.view;
    exports com.lossantos.login.view.components;
}
