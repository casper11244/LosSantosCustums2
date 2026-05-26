package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.ViewportLayout;
import javafx.animation.RotateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.StrokeLineCap;

/**
 * Pantalla de espera a pantalla completa que se muestra durante el
 * "traslado" entre interfaces: al cerrar sesion (mientras arranca el
 * login) o al abrir otra aplicacion.
 *
 * <p>Se coloca como una capa (overlay) por encima del contenido actual.
 * Asi, en lugar de quedar la pantalla en blanco mientras el proceso nuevo
 * arranca, el usuario ve una transicion visual cuidada: el logo, un
 * spinner girando y un mensaje de estado.</p>
 *
 * <p>Uso tipico:</p>
 * <pre>
 *   LogoutOverlay overlay = new LogoutOverlay("Cerrando sesion...");
 *   rootStackPane.getChildren().add(overlay);
 *   overlay.playIn();
 * </pre>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class LogoutOverlay extends StackPane {

    /** Etiqueta de estado, editable mientras la transicion ocurre. */
    private final Label statusLabel = new Label();

    /** Animacion de giro continuo del spinner. */
    private RotateTransition spin;

    /**
     * Crea la pantalla de espera con un titulo inicial.
     *
     * @param titulo mensaje principal (p. ej. "Cerrando sesion...")
     */
    public LogoutOverlay(String titulo) {
        getStyleClass().add("logout-overlay");
        setAlignment(Pos.CENTER);
        // Cubre toda la ventana y bloquea el contenido de fondo
        setStyle("-fx-background-color: rgba(8, 10, 16, 0.92);");
        setPickOnBounds(true);

        VBox center = buildCenter(titulo);
        getChildren().add(center);
    }

    /**
     * Construye el bloque central: logo, spinner, titulo y subtitulo.
     *
     * @param titulo mensaje principal
     * @return contenedor vertical centrado
     */
    private VBox buildCenter(String titulo) {
        // --- Logo (con texto de respaldo si no carga la imagen) ---
        StackPane logoBox = new StackPane();
        try {
            Image img = new Image(getClass().getResourceAsStream(
                    "/com/lossantos/workshopmanager/images/logo.png"));
            ImageView logo = new ImageView(img);
            logo.setPreserveRatio(true);
            logo.setFitWidth(210);
            logo.setSmooth(true);
            logoBox.getChildren().add(logo);
        } catch (Exception ex) {
            Label fallback = new Label("LOS SANTOS\nCUSTOMS");
            fallback.getStyleClass().add("logo-fallback");
            logoBox.getChildren().add(fallback);
        }

        // --- Spinner: arco que gira indefinidamente ---
        Arc arc = new Arc(0, 0, 22, 22, 90, 280);
        arc.getStyleClass().add("logout-spinner");
        arc.setStrokeLineCap(StrokeLineCap.ROUND);
        // Estilo por si el CSS del tema no define la clase
        arc.setStyle("-fx-fill: transparent;"
                + "-fx-stroke: #ff7a18;"
                + "-fx-stroke-width: 4;");
        StackPane spinner = new StackPane(arc);
        spinner.setPrefSize(60, 60);
        spin = Animations.spinForever(arc);

        // --- Textos ---
        Label eyebrow = new Label("U N   M O M E N T O");
        eyebrow.getStyleClass().add("logout-eyebrow");
        eyebrow.setStyle("-fx-text-fill: #ff9d4d; -fx-font-size: 11px;");

        Label title = new Label(titulo);
        title.getStyleClass().add("logout-title");
        title.setStyle("-fx-text-fill: white;"
                + "-fx-font-size: 22px; -fx-font-weight: bold;");

        statusLabel.setText("Preparando la pantalla de inicio de sesion...");
        statusLabel.getStyleClass().add("logout-status");
        statusLabel.setWrapText(true);
        ViewportLayout.whenOnScene(statusLabel, scene ->
                ViewportLayout.bindMaxWidth(statusLabel, scene.widthProperty(),
                        ViewportLayout.STATUS_LABEL_RATIO));
        statusLabel.setStyle("-fx-text-fill: #aab1c4; -fx-font-size: 13px;");

        VBox center = new VBox(16,
                logoBox, spinner, eyebrow, title, statusLabel);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40));
        return center;
    }

    /**
     * Reproduce la animacion de entrada del overlay.
     *
     * <p>El spinner ya gira desde que se construye el overlay; este metodo
     * solo anima la aparicion de la capa.</p>
     */
    public void playIn() {
        Animations.fadeIn(this, 260);
        if (spin != null && spin.getStatus() != javafx.animation.Animation.Status.RUNNING) {
            spin.play();
        }
    }

    /**
     * Actualiza el mensaje de estado mostrado al usuario.
     *
     * @param texto nuevo mensaje
     */
    public void setStatus(String texto) {
        statusLabel.setText(texto);
    }
}
