package com.lossantos.mechanic.view.components;

import com.lossantos.mechanic.session.UserSession;
import com.lossantos.mechanic.util.Animations;
import com.lossantos.mechanic.util.Icons;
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
 * Menu lateral (sidebar) de la interfaz del Mecanico.
 *
 * <p>Contiene:</p>
 * <ul>
 *   <li>El logo de Los Santos Customs en la parte superior.</li>
 *   <li>Un menu de navegacion con items simples y grupos desplegables,
 *       organizados por secciones segun el alcance del rol Mecanico.</li>
 *   <li>Una tarjeta de usuario y el boton de Cerrar Sesion al fondo.</li>
 * </ul>
 *
 * <p>El mecanico solo ve lo que le corresponde: sus servicios, los vehiculos
 * y citas (consulta), el registro de mano de obra y repuestos, el inventario
 * (consulta), su perfil y los ajustes de la aplicacion.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 2.0.0
 */
public class MechanicSidebar extends VBox {

    /** Todos los items navegables, para gestionar la seleccion. */
    private final List<NavItem> allItems = new ArrayList<>();

    /** Callback de navegacion (recibe el id de la seccion). */
    private Consumer<String> onNavigate = id -> { };

    /** Callback de cierre de sesion. */
    private Runnable onLogout = () -> { };

    /**
     * Construye el menu lateral completo.
     */
    public MechanicSidebar() {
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
                    "/com/lossantos/mechanic/images/logo.png"));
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
     * Construye el menu de navegacion del mecanico, agrupado por secciones.
     */
    private void buildNav() {
        VBox nav = new VBox(4);
        nav.getStyleClass().add("nav-list");
        nav.setPadding(new Insets(8, 12, 8, 12));

        // --- Item principal: panel de resumen ---
        nav.getChildren().add(simpleItem("dashboard",
                Icons.dashboard(), "Panel de Resumen"));

        // --- Seccion: mi trabajo ---
        nav.getChildren().add(sectionLabel("MI TRABAJO"));

        NavGroup taller = new NavGroup(Icons.wrench(), "Taller");
        taller.addItem(subItem("servicios", Icons.wrench(),    "Mis Servicios"));
        taller.addItem(subItem("vehiculos", Icons.car(),       "Vehiculos"));
        taller.addItem(subItem("citas",     Icons.calendar(),  "Citas"));
        nav.getChildren().add(taller);

        // --- Seccion: registro de la reparacion ---
        nav.getChildren().add(sectionLabel("REGISTRO"));

        NavGroup registro = new NavGroup(Icons.checklist(), "Registro de Reparacion");
        registro.addItem(subItem("manoObra",
                Icons.checklist(), "Mano de Obra"));
        registro.addItem(subItem("repuestosUsados",
                Icons.inventory(), "Repuestos Usados"));
        nav.getChildren().add(registro);

        // --- Item: inventario (consulta) ---
        nav.getChildren().add(simpleItem("inventario",
                Icons.inventory(), "Inventario"));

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
     * Construye el pie del sidebar con la tarjeta del mecanico y el boton
     * de cerrar sesion.
     */
    private void buildFooter() {
        VBox footer = new VBox(8);
        footer.getStyleClass().add("sidebar-footer");
        footer.setPadding(new Insets(12));

        String iniciales = "MT";
        String nombre = "Mecanico";
        String rolTxt = "Sin sesion de login";
        if (UserSession.empleado().isPresent()) {
            var emp = UserSession.empleado().get();
            iniciales = iniciales(emp.nombreCompleto());
            nombre = emp.nombreCompleto();
            rolTxt = "Empleado #" + emp.idEmpleado();
        }

        StackPane avatar = new StackPane(new Label(iniciales));
        avatar.getStyleClass().add("user-avatar");

        Label name = new Label(nombre);
        name.getStyleClass().add("user-name");
        Label role = new Label(rolTxt);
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

    private static String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "MT";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(partes[0].charAt(0)));
        if (partes.length > 1) {
            sb.append(Character.toUpperCase(partes[1].charAt(0)));
        }
        return sb.toString();
    }
}
