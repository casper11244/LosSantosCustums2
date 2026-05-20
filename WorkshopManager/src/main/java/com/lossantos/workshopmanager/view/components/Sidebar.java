package com.lossantos.workshopmanager.view.components;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import com.lossantos.workshopmanager.util.Icons;
import java.util.ArrayList;
import java.util.List;
public class Sidebar extends VBox {
    private VBox contentBox;
    private List<NavItem> navItems;
    private ScrollPane scrollPane;
    private boolean isCollapsed = false;
    public Sidebar() {
        super(0);
        navItems = new ArrayList<>();
        initializeUI();
        createMenuItems();
    }
    private void initializeUI() {
        this.setPrefWidth(240);
        this.setStyle("-fx-background-color: #16213e; -fx-border-color: #2d4059; -fx-border-width: 0 2 0 0;");
        VBox headerBox = createHeaderBox();
        this.getChildren().add(headerBox);
        contentBox = new VBox(5);
        contentBox.setPadding(new Insets(10, 0, 10, 0));
        contentBox.setStyle("-fx-background-color: transparent;");
        scrollPane = new ScrollPane(contentBox);
        scrollPane.setStyle("-fx-control-inner-background: #16213e; -fx-border-width: 0;");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.getChildren().add(scrollPane);
    }
    private VBox createHeaderBox() {
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15, 15, 15, 15));
        header.setStyle("-fx-background-color: rgba(124, 58, 237, 0.1);");
        Label title = new Label("LOS SANTOS");
        title.setFont(Font.font("Arial Black", 16));
        title.setStyle("-fx-text-fill: #fbbf24; -fx-font-weight: bold;");
        Label subtitle = new Label("CUSTOMS");
        subtitle.setFont(Font.font("Arial Black", 14));
        subtitle.setStyle("-fx-text-fill: #7c3aed;");
        header.getChildren().addAll(title, subtitle);
        return header;
    }
    private void createMenuItems() {
        addMenuItem("Dashboard", Icons.getDashboardIcon(), () -> {});
        addMenuItem("Clientes", Icons.getClientesIcon(), () -> {});
        addMenuItem("Vehículos", Icons.getVehiculosIcon(), () -> {});
        addMenuItem("Citas", Icons.getCitasIcon(), () -> {});
        addMenuItem("Servicios", Icons.getServiciosIcon(), () -> {});
        addMenuItem("Repuestos", Icons.getRepuestosIcon(), () -> {});
        addMenuItem("Empleados", Icons.getEmpleadosIcon(), () -> {});
        addMenuItem("Pagos", Icons.getPagosIcon(), () -> {});
        addMenuItem("Facturación", Icons.getFacturacionIcon(), () -> {});
    }
    public void addMenuItem(String text, javafx.scene.shape.SVGPath icon, Runnable onClickAction) {
        NavItem item = new NavItem(text, icon);
        item.setOnClickAction(() -> {
            selectItem(item);
            onClickAction.run();
        });
        navItems.add(item);
        contentBox.getChildren().add(item);
        if (navItems.size() == 1) item.setSelected(true);
    }
    private void selectItem(NavItem item) {
        for (NavItem navItem : navItems) {
            navItem.setSelected(false);
        }
        item.setSelected(true);
    }
    public void selectItemByIndex(int index) {
        if (index >= 0 && index < navItems.size()) {
            selectItem(navItems.get(index));
        }
    }
}
