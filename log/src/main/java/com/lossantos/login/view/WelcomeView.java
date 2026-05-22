package com.lossantos.login.view;

import com.lossantos.login.config.AccentPalette;
import com.lossantos.login.config.LoginConfig;
import com.lossantos.login.service.AuthService;
import com.lossantos.login.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.function.Consumer;

/**
 * Pantalla de bienvenida que se muestra tras un login exitoso.
 *
 * Esta entrega es SOLO LA INTERFAZ DE LOGIN. Por eso, en lugar de abrir el
 * panel real de cada area, esta vista actua como PLACEHOLDER: confirma el
 * acceso e indica que interfaz deberia abrirse segun el rol del usuario.
 *
 * Ejemplo: si el rol es "almacen", muestra "Abriste interfaz Almacen".
 *
 * El desarrollador conecta aqui la interfaz real de cada area (Almacen,
 * Recepcion, Jefe de Taller, Mecanicos) usando el callback que prefiera;
 * los datos de la sesion estan disponibles en {@link AuthService.Sesion}.
 */
public final class WelcomeView {

    private final StackPane root = new StackPane();
    private final LoginConfig cfg = LoginConfig.getInstance();

    private Runnable onLogout = () -> { };

    public WelcomeView(AuthService.Sesion sesion) {
        build(sesion);
    }

    public Region getRoot() {
        return root;
    }

    /** Se invoca al pulsar "Cerrar sesion". */
    public void setOnLogout(Runnable handler) {
        this.onLogout = handler != null ? handler : () -> { };
    }

    // =====================================================================
    //  CONSTRUCCION
    // =====================================================================
    private void build(AuthService.Sesion sesion) {
        root.getStyleClass().addAll("root", "welcome-root");
        applyAccentVariables();

        AccentPalette pal = cfg.getPalette();
        String rol = sesion.rolLegible();

        // ---- Insignia circular con check ----
        SVGPath check = new SVGPath();
        check.setContent("M20 6L9 17l-5-5");
        check.getStyleClass().add("ico");
        StackPane badge = new StackPane(check);
        badge.getStyleClass().add("welcome-badge");
        badge.setStyle("-fx-background-color: linear-gradient(to bottom right, "
                + pal.c1() + ", " + pal.c3() + ");");

        // ---- Texto principal ----
        Label eyebrow = new Label("A C C E S O   C O N C E D I D O");
        eyebrow.getStyleClass().add("welcome-eyebrow");

        // "Abriste interfaz <Rol>"
        Text t1 = new Text("Abriste interfaz ");
        t1.getStyleClass().add("welcome-title");
        Text t2 = new Text(rol);
        t2.getStyleClass().add("welcome-role");
        t2.setStyle("-fx-fill: linear-gradient(to right, "
                + pal.c1() + ", " + pal.c2() + ", " + pal.c3() + ");");
        TextFlow titleFlow = new TextFlow(t1, t2);
        titleFlow.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        titleFlow.setMaxWidth(560);

        Label sub = new Label(
                "Esta es una pantalla de demostracion del login. "
              + "Aqui se conectaria la interfaz real de tu area.");
        sub.getStyleClass().add("welcome-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(440);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // ---- Tarjeta con datos de la sesion ----
        VBox card = new VBox(0);
        card.getStyleClass().add("welcome-card");
        card.setMaxWidth(420);
        card.getChildren().addAll(
                detailRow("Rol detectado", rol),
                divider(),
                detailRow("idRol (API)",
                        sesion.idRol() == null || sesion.idRol().isBlank()
                                ? "(no especificado)" : sesion.idRol()),
                divider(),
                detailRow("Correo", sesion.email()),
                divider(),
                detailRow("idAutenticacion",
                        sesion.idAutenticacion() >= 0
                                ? String.valueOf(sesion.idAutenticacion())
                                : "(no especificado)"));

        // ---- Boton volver al login ----
        Label logout = new Label("Cerrar sesion");
        logout.getStyleClass().add("welcome-btn");
        logout.setOnMouseClicked(e -> onLogout.run());
        Animations.attachPressBounce(logout);

        VBox center = new VBox(16, badge, eyebrow, titleFlow, sub, card, logout);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40));

        root.getChildren().add(center);

        Animations.popIn(badge, 420);
        Animations.staggerInUp(90, eyebrow, titleFlow, sub, card, logout);
    }

    private HBox detailRow(String key, String value) {
        Label k = new Label(key);
        k.getStyleClass().add("welcome-detail-key");
        k.setMinWidth(150);

        Label v = new Label(value);
        v.getStyleClass().add("welcome-detail-val");
        HBox.setHgrow(v, Priority.ALWAYS);

        HBox row = new HBox(12, k, v);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 0, 10, 0));
        return row;
    }

    /** Linea separadora fina entre filas de la tarjeta. */
    private Region divider() {
        Region d = new Region();
        d.getStyleClass().add("welcome-divider");
        return d;
    }

    /** Inyecta las variables de acento para que el CSS las use. */
    private void applyAccentVariables() {
        String[] c = cfg.getPalette().colors();
        root.setStyle(
                "-a-c1: " + c[0] + ";"
              + "-a-c2: " + c[1] + ";"
              + "-a-c3: " + c[2] + ";"
              + "-a-c4: " + c[3] + ";");
    }
}
