package com.lossantos.receptionist.view.components;

import com.lossantos.receptionist.util.Animations;
import com.lossantos.receptionist.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Menu lateral (sidebar) de la interfaz del Recepcionista.
 *
 * <p>Contiene:</p>
 * <ul>
 *   <li>El logo de Los Santos Customs en la parte superior.</li>
 *   <li>Un menu de navegacion con items simples y grupos desplegables,
 *       organizados por secciones segun el alcance del rol Recepcionista.</li>
 *   <li>Una tarjeta de usuario y el boton de Cerrar Sesion al fondo.</li>
 * </ul>
 *
 * <p>El recepcionista solo ve lo que le corresponde: clientes, vehiculos,
 * citas, los servicios (consulta), los pagos y la facturacion, ademas de su
 * perfil y los ajustes de la aplicacion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public class ReceptionistSidebar extends VBox {

    /** Todos los items navegables, para gestionar la seleccion. */
    private final List<NavItem> allItems = new ArrayList<>();

    /** Callback de navegacion (recibe el id de la seccion). */
    private Consumer<String> onNavigate = id -> { };

    /** Callback de cierre de sesion. */
    private Runnable onLogout = () -> { };

    /**
     * Construye el menu lateral completo.
     */
    public ReceptionistSidebar() {
        getStyleClass().add("sidebar");
        setMinWidth(264);
        setPrefWidth(264);

        buildLogo();
        buildNav();
        buildFooter();
    }

    /**
     * Define el manejador de navegacion entre secciones.
     *
     * @param handler accion que recibe el id de la seccion destino
     */
    public void setOnNavigate(Consumer<String> handler) {
        this.onNavigate = handler;
    }

    /**
     * Define el manejador de cierre de sesion.
     *
     * @param handler accion a ejecutar al cerrar sesion
     */
    public void setOnLogout(Runnable handler) {
        this.onLogout = handler;
    }

    // =====================================================================
    //  LOGO
    // =====================================================================
    /**
     * Construye la cabecera del sidebar con el logo de Los Santos Customs.
     */
    private void buildLogo() {
        StackPane logoBox = new StackPane();
        logoBox.getStyleClass().add("logo-box");

        try {
            Image img = new Image(getClass().getResourceAsStream(
                    "/com/lossantos/receptionist/images/logo.png"));
            ImageView logo = new ImageView(img);
            logo.setPreserveRatio(true);
            logo.setFitWidth(190);
            logo.setSmooth(true);
            logoBox.getChildren().add(logo);
            Animations.fadeIn(logo, 700);
        } catch (Exception ex) {
            Label fallback = new Label("LOS SANTOS\nCUSTOMS");
            fallback.getStyleClass().add("logo-fallback");
            logoBox.getChildren().add(fallback);
        }

        getChildren().add(logoBox);
    }

    // =====================================================================
    //  NAVEGACION
    // =====================================================================
    /**
     * Construye el menu de navegacion de la recepcion, agrupado por secciones.
     */
    private void buildNav() {
        VBox nav = new VBox(4);
        nav.getStyleClass().add("nav-list");
        nav.setPadding(new Insets(8, 12, 8, 12));

        // --- Item principal: panel de resumen ---
        nav.getChildren().add(simpleItem("dashboard",
                Icons.dashboard(), "Panel de Resumen"));

        // --- Seccion: atencion al cliente ---
        nav.getChildren().add(sectionLabel("ATENCION AL CLIENTE"));

        NavGroup atencion = new NavGroup(Icons.clients(), "Recepcion");
        atencion.addItem(subItem("clientes",
                Icons.user(), "Clientes"));
        atencion.addItem(subItem("vehiculos",
                Icons.car(), "Vehiculos"));
        atencion.addItem(subItem("citas",
                Icons.calendar(), "Citas"));
        nav.getChildren().add(atencion);

        // --- Seccion: operacion y seguimiento ---
        nav.getChildren().add(sectionLabel("OPERACION"));

        NavGroup operacion = new NavGroup(Icons.wrench(), "Seguimiento");
        operacion.addItem(subItem("servicios",
                Icons.wrench(), "Servicios"));
        operacion.addItem(subItem("historial",
                Icons.history(), "Historial Vehiculo"));
        operacion.addItem(subItem("mecanicos",
                Icons.mechanic(), "Mecanicos"));
        operacion.addItem(subItem("inventario",
                Icons.inventory(), "Inventario"));
        operacion.addItem(subItem("talleres",
                Icons.shop(), "Talleres"));
        nav.getChildren().add(operacion);

        // --- Seccion: cobros ---
        nav.getChildren().add(sectionLabel("COBROS"));

        NavGroup cobros = new NavGroup(Icons.payment(), "Cobranza");
        cobros.addItem(subItem("pagos",
                Icons.payment(), "Pagos"));
        cobros.addItem(subItem("facturacion",
                Icons.invoice(), "Facturacion"));
        nav.getChildren().add(cobros);

        // --- Seccion: cuenta ---
        nav.getChildren().add(sectionLabel("CUENTA"));

        nav.getChildren().add(simpleItem("perfil",
                Icons.user(), "Mi Perfil"));
        nav.getChildren().add(simpleItem("ajustes",
                Icons.gear(), "Ajustes"));

        ScrollPane scroll = new ScrollPane(nav);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("nav-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        getChildren().add(scroll);

        // Selecciona el panel de resumen por defecto
        if (!allItems.isEmpty()) {
            select(allItems.get(0));
        }
    }

    /**
     * Crea un item de navegacion simple (sin subitems).
     *
     * @param id   identificador de la seccion
     * @param icon icono del item
     * @param text texto visible
     * @return item de navegacion configurado
     */
    private NavItem simpleItem(String id, SVGPath icon, String text) {
        NavItem item = new NavItem(id, icon, text, false);
        allItems.add(item);
        item.setOnMouseClicked(e -> {
            select(item);
            onNavigate.accept(id);
        });
        return item;
    }

    /**
     * Crea un subitem de navegacion (dentro de un grupo desplegable).
     *
     * @param id   identificador de la seccion
     * @param icon icono del subitem
     * @param text texto visible
     * @return subitem de navegacion configurado
     */
    private NavItem subItem(String id, SVGPath icon, String text) {
        NavItem item = new NavItem(id, icon, text, true);
        allItems.add(item);
        item.setOnMouseClicked(e -> {
            select(item);
            onNavigate.accept(id);
        });
        return item;
    }

    /**
     * Crea una etiqueta de seccion del menu.
     *
     * @param text texto de la seccion
     * @return etiqueta estilizada
     */
    private Label sectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("nav-section-label");
        return lbl;
    }

    /**
     * Marca un item como seleccionado y deselecciona los demas.
     *
     * @param selected item a marcar como activo
     */
    private void select(NavItem selected) {
        for (NavItem item : allItems) {
            item.setSelected(item == selected);
        }
    }

    // =====================================================================
    //  PIE: TARJETA DE USUARIO + CERRAR SESION
    // =====================================================================
    /**
     * Construye el pie del sidebar con la tarjeta del recepcionista y el
     * boton de cerrar sesion.
     */
    private void buildFooter() {
        VBox footer = new VBox(8);
        footer.getStyleClass().add("sidebar-footer");
        footer.setPadding(new Insets(12));

        // Tarjeta de usuario (recepcionista actual)
        StackPane avatar = new StackPane(new Label("DN"));
        avatar.getStyleClass().add("user-avatar");

        Label name = new Label("Diana Nunez");
        name.getStyleClass().add("user-name");
        Label role = new Label("Recepcionista");
        role.getStyleClass().add("user-role");
        VBox userText = new VBox(0, name, role);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox userCard = new HBox(10, avatar, userText, spacer);
        userCard.getStyleClass().add("user-card");
        userCard.setAlignment(Pos.CENTER_LEFT);

        // Boton de cerrar sesion
        SVGPath logoutIcon = Icons.logout();
        logoutIcon.getStyleClass().add("logout-icon");
        Label logoutLbl = new Label("Cerrar Sesion");
        logoutLbl.getStyleClass().add("logout-label");
        HBox logoutBtn = new HBox(10, new StackPane(logoutIcon), logoutLbl);
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setOnMouseClicked(e -> onLogout.run());
        Animations.attachPressBounce(logoutBtn);

        footer.getChildren().addAll(userCard, logoutBtn);
        getChildren().add(footer);
    }
}
