package com.lossantos.workshopmanager.view.components;

import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.util.Animations;
import com.lossantos.workshopmanager.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Menu lateral (sidebar) de WorkshopManager.
 *
 * Contiene:
 *   - El logo de Los Santos Customs en la esquina superior.
 *   - Un menu de navegacion con items simples y grupos desplegables.
 *   - El boton de Cerrar Sesion al fondo.
 *
 * El jefe de taller tiene acceso a TODOS los modulos de la API.
 */
public class Sidebar extends VBox {

    private final List<NavItem> allItems = new ArrayList<>();
    private Consumer<String> onNavigate = id -> { };
    private Runnable onLogout = () -> { };
    private Label userAvatarLabel;
    private Label userNameLabel;
    private Label userRoleLabel;

    public Sidebar() {
        getStyleClass().add("sidebar");
        setMinWidth(264);
        setPrefWidth(264);

        buildLogo();
        buildNav();
        buildFooter();
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    // =====================================================================
    //  LOGO
    // =====================================================================
    private void buildLogo() {
        StackPane logoBox = new StackPane();
        logoBox.getStyleClass().add("logo-box");

        try {
            Image img = new Image(getClass().getResourceAsStream(
                    "/com/lossantos/workshopmanager/images/logo.png"));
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
    private void buildNav() {
        VBox nav = new VBox(4);
        nav.getStyleClass().add("nav-list");
        nav.setPadding(new Insets(8, 12, 8, 12));

        // --- Item principal: Dashboard ---
        nav.getChildren().add(simpleItem("dashboard", Icons.dashboard(), "Panel de Control"));

        nav.getChildren().add(sectionLabel("OPERACION"));

        // --- Grupo desplegable: Operacion del taller ---
        NavGroup operacion = new NavGroup(Icons.wrench(), "Taller");
        operacion.addItem(subItem("clientes",   Icons.clients(),  "Clientes"));
        operacion.addItem(subItem("vehiculos",  Icons.cars(),     "Vehiculos"));
        operacion.addItem(subItem("citas",      Icons.calendar(), "Citas"));
        operacion.addItem(subItem("servicios",  Icons.wrench(),   "Servicios"));
        nav.getChildren().add(operacion);

        // --- Grupo desplegable: Inventario ---
        NavGroup inventario = new NavGroup(Icons.inventory(), "Inventario");
        inventario.addItem(subItem("repuestos",   Icons.inventory(), "Repuestos"));
        inventario.addItem(subItem("proveedores", Icons.supplier(),  "Proveedores"));
        nav.getChildren().add(inventario);

        // --- Grupo desplegable: Finanzas ---
        NavGroup finanzas = new NavGroup(Icons.payment(), "Finanzas");
        finanzas.addItem(subItem("pagos",       Icons.payment(), "Pagos"));
        finanzas.addItem(subItem("facturacion", Icons.invoice(), "Facturacion"));
        nav.getChildren().add(finanzas);

        nav.getChildren().add(sectionLabel("ADMINISTRACION"));

        // --- Grupo desplegable: Personal ---
        NavGroup personal = new NavGroup(Icons.employees(), "Personal");
        personal.addItem(subItem("empleados", Icons.employees(), "Empleados"));
        personal.addItem(subItem("mecanicos", Icons.mechanic(),  "Mecanicos"));
        nav.getChildren().add(personal);

        // --- Grupo desplegable: Catalogos ---
        NavGroup catalogos = new NavGroup(Icons.catalog(), "Catalogos");
        catalogos.addItem(subItem("talleres",        Icons.shop(),    "Talleres"));
        catalogos.addItem(subItem("tipo-servicio",   Icons.wrench(),  "Tipos de Servicio"));
        catalogos.addItem(subItem("estado-servicio", Icons.wrench(),  "Estados de Servicio"));
        catalogos.addItem(subItem("estado-cita",     Icons.calendar(),"Estados de Cita"));
        catalogos.addItem(subItem("estado-pago",     Icons.payment(), "Estados de Pago"));
        catalogos.addItem(subItem("tipo-pago",       Icons.payment(), "Tipos de Pago"));
        catalogos.addItem(subItem("metodo",          Icons.payment(), "Metodos de Pago"));
        catalogos.addItem(subItem("marcas",          Icons.cars(),    "Marcas"));
        catalogos.addItem(subItem("categorias",      Icons.cars(),    "Categorias"));
        nav.getChildren().add(catalogos);

        nav.getChildren().add(sectionLabel("SISTEMA"));

        // --- Item: Ajustes ---
        nav.getChildren().add(simpleItem("ajustes", Icons.settings(), "Ajustes"));

        ScrollPane scroll = new ScrollPane(nav);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("nav-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        getChildren().add(scroll);

        // selecciona dashboard por defecto
        if (!allItems.isEmpty()) {
            select(allItems.get(0));
        }
    }

    private NavItem simpleItem(String id, javafx.scene.shape.SVGPath icon, String text) {
        NavItem item = new NavItem(id, icon, text, false);
        allItems.add(item);
        item.setOnMouseClicked(e -> {
            select(item);
            onNavigate.accept(id);
        });
        return item;
    }

    private NavItem subItem(String id, javafx.scene.shape.SVGPath icon, String text) {
        NavItem item = new NavItem(id, icon, text, true);
        allItems.add(item);
        item.setOnMouseClicked(e -> {
            select(item);
            onNavigate.accept(id);
        });
        return item;
    }

    private Label sectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("nav-section-label");
        return lbl;
    }

    /** Marca un item como seleccionado y deselecciona los demas. */
    private void select(NavItem selected) {
        for (NavItem item : allItems) {
            item.setSelected(item == selected);
        }
    }

    // =====================================================================
    //  PIE: CERRAR SESION
    // =====================================================================
    private void buildFooter() {
        VBox footer = new VBox(0);
        footer.getStyleClass().add("sidebar-footer");
        footer.setPadding(new Insets(12));

        // tarjeta de usuario (jefe de taller) -> abre perfil al hacer clic
        userAvatarLabel = new Label("JT");
        StackPane avatar = new StackPane(userAvatarLabel);
        avatar.getStyleClass().add("user-avatar");

        userNameLabel = new Label("Jefe de Taller");
        userNameLabel.getStyleClass().add("user-name");
        userRoleLabel = new Label("Acceso total");
        userRoleLabel.getStyleClass().add("user-role");
        VBox userText = new VBox(0, userNameLabel, userRoleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox userCard = new HBox(10, avatar, userText, spacer);
        userCard.getStyleClass().addAll("user-card", "user-card-clickable");
        userCard.setAlignment(Pos.CENTER_LEFT);
        userCard.setCursor(Cursor.HAND);
        userCard.setOnMouseClicked(e -> onNavigate.accept("perfil"));
        Animations.attachPressBounce(userCard);
        refreshUserCard();

        // boton cerrar sesion
        var logoutIcon = Icons.logout();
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

    /** Actualiza nombre e iniciales del jefe desde GET /api/empleado. */
    public void refreshUserCard() {
        Models.Empleado jefe = ApiService.jefeDeTaller();
        if (jefe == null) {
            userAvatarLabel.setText("JT");
            userNameLabel.setText("Jefe de Taller");
            userRoleLabel.setText("Sin datos en API");
            return;
        }
        userAvatarLabel.setText(iniciales(jefe.nombreCompleto()));
        String nombre = jefe.nombreCompleto();
        userNameLabel.setText(nombre == null || nombre.isBlank() ? "Jefe de Taller" : nombre);
        String rol = jefe.puesto();
        if (rol == null || rol.isBlank()) {
            rol = jefe.rol();
        }
        userRoleLabel.setText(rol == null || rol.isBlank() ? "Acceso total" : rol);
    }

    private static String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "JT";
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
