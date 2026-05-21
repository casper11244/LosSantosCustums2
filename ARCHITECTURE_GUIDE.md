# 🎨 GUÍA DE ESTILOS Y ARQUITECTURA - WorkshopManager

**Autor:** GitHub Copilot
**Versión:** 1.0.0
**Fecha:** Mayo 2026
**Objetivo:** Documentar los estilos, componentes y patrones de código para que nuevos programadores repliquen el sistema para diferentes roles.

---

## 📋 TABLA DE CONTENIDOS

1. [Arquitectura General](#arquitectura-general)
2. [Componentes UI Reutilizables](#componentes-ui-reutilizables)
3. [Patrones de Código](#patrones-de-código)
4. [Colores y Temas](#colores-y-temas)
5. [Convenciones de Nomenclatura](#convenciones-de-nomenclatura)
6. [Estructura de Carpetas](#estructura-de-carpetas)
7. [Guía Paso a Paso para Nuevas Interfaces](#guía-paso-a-paso-para-nuevas-interfaces)

---

## 🏗️ ARQUITECTURA GENERAL

### Flujo del Sistema

```
┌──────────────────────────────────────────────────────────────┐
│                        APLICACIÓN PRINCIPAL                  │
│              (WorkshopManagerApp / Launcher)                  │
└──────────────────────────────────────────────────────────────┘
                              ↓
        ┌─────────────────────────────────────────┐
        │           MainView (Contenedor)         │
        │  ┌─────────────┬─────────────────────┐  │
        │  │  Sidebar    │     TopBar          │  │
        │  │   (Menú)    │  (Título/Usuario)   │  │
        │  └─────────────┴─────────────────────┘  │
        │  ┌───────────────────────────────────┐  │
        │  │   ContentArea (Área de Contenido) │  │
        │  │   (Cambia según navegación)       │  │
        │  └───────────────────────────────────┘  │
        └─────────────────────────────────────────┘
                              ↓
        ┌──────────────────────────────────────────┐
        │        ViewRegistry (Router)             │
        │   Devuelve la vista según el ID          │
        └──────────────────────────────────────────┘
                              ↓
        ┌──────────────────────────────────────────┐
        │    PageFactory o Vistas Personalizadas   │
        │   (Clientes, Vehículos, etc.)            │
        └──────────────────────────────────────────┘
```

### Capas de la Aplicación

```
┌────────────────────────────────────────────┐
│         CAPA DE PRESENTACIÓN (UI)          │
│  • View (Vistas)                           │
│  • Components (Componentes reutilizables)  │
│  • Forms (Formularios)                     │
│  • Util (Utilidades de UI)                 │
└────────────────────────────────────────────┘
                     ↓
┌────────────────────────────────────────────┐
│         CAPA DE LÓGICA DE NEGOCIOS         │
│  • Service (ApiService, MockDataProvider)  │
│  • Util (Animations, ApiEventBus, etc.)    │
└────────────────────────────────────────────┘
                     ↓
┌────────────────────────────────────────────┐
│         CAPA DE DATOS / CONFIGURACIÓN      │
│  • Model (DTOs/Records)                    │
│  • Config (ApiConfig, ApiResource)         │
└────────────────────────────────────────────┘
                     ↓
┌────────────────────────────────────────────┐
│              CAPA DE RED (HTTP)             │
│  • HttpClient + Jackson JSON                │
│  • Endpoints REST API                      │
└────────────────────────────────────────────┘
```

---

## 🧩 COMPONENTES UI REUTILIZABLES

### 1. PageFactory - Constructor de Páginas

**Ubicación:** `view/components/PageFactory.java`

**Propósito:** Crear páginas con tabla y acciones CRUD de forma consistente.

**Métodos principales:**

```java
// Crear una página simple con tabla (sin CRUD)
public static <T> VBox tablePage(
    String title, 
    String subtitle, 
    TableView<T> table, 
    Supplier<List<T>> dataSupplier
)

// Crear una página con tabla Y acciones CRUD (crear, editar, eliminar)
public static <T> VBox tablePageWithActions(
    String title,                    // Título de la página
    String subtitle,                 // Descripción corta
    TableView<T> table,             // Tabla ya configurada con columnas
    Supplier<List<T>> dataSupplier, // Cómo obtener datos (ej: ApiService::clientes)
    Runnable onNew,                 // Callback cuando hace clic en "Nuevo"
    Consumer<T> onEdit,             // Callback cuando hace clic en "Editar"
    Consumer<T> onDelete            // Callback cuando hace clic en "Eliminar"
)

// Crear una columna de tabla simple
public static <T> TableColumn<T, String> col(
    String header,              // Nombre del encabezado
    Function<T, String> extractor  // Cómo extraer el valor (lambda)
)

// Crear una tabla con datos
public static <T> TableView<T> tableOf(List<T> data)

// Crear un botón con icono
public static Button iconButton(SVGPath icon, String text, String styleClass)
```

**Ejemplo de uso:**

```java
// 1. Crear tabla
TableView<Models.Cliente> tabla = PageFactory.tableOf(ApiService.clientes());

// 2. Configurar columnas
tabla.getColumns().setAll(
    PageFactory.col("ID", c -> String.valueOf(c.idCliente())),
    PageFactory.col("Nombre", c -> c.nombreCompleto()),
    PageFactory.col("Telefono", c -> c.telefono())
);

// 3. Crear página con CRUD
VBox pagina = PageFactory.tablePageWithActions(
    "Clientes",                                    // Título
    "Gestión de clientes del taller",             // Subtítulo
    tabla,                                         // Tabla
    ApiService::clientes,                         // Cómo refrescar datos
    () -> ClienteFormBuilder.showNewClienteDialog(),    // Nuevo
    cliente -> ClienteFormBuilder.showEditClienteDialog(cliente), // Editar
    cliente -> ApiService.delete(ApiResource.CLIENTES, cliente.idCliente()) // Eliminar
);
```

---

### 2. FormDialog - Diálogos Modales para Formularios

**Ubicación:** `view/components/FormDialog.java`

**Propósito:** Mostrar un diálogo modal con formulario para crear/editar registros.

**Constructor:**

```java
public FormDialog(
    String title,           // Título del diálogo (ej: "Crear nuevo cliente")
    VBox formContent,       // VBox con los campos del formulario
    OnSubmit onSubmit       // Callback cuando hace clic en "Guardar"
)
```

**Uso:**

```java
// Crear formulario
VBox formulario = new VBox(16);
formulario.setPadding(new Insets(12));
TextField nombre = new TextField();
nombre.setPromptText("Ej: Juan");
nombre.getStyleClass().add("form-input");
formulario.getChildren().add(nombre);

// Crear y mostrar diálogo
FormDialog dialogo = new FormDialog(
    "Crear nuevo cliente",
    formulario,
    () -> {
        // Este código se ejecuta cuando hace clic en "Guardar"
        String valor = nombre.getText();
        System.out.println("Nombre ingresado: " + valor);
    }
);

dialogo.show();
```

---

### 3. Icons - Iconos SVG Personalizados

**Ubicación:** `util/Icons.java`

**Propósito:** Proporcionar iconos SVG reutilizables para la interfaz.

**Iconos disponibles:**

```java
Icons.clients()      // Icono de personas/clientes
Icons.calendar()     // Icono de calendario
Icons.wrench()       // Icono de herramienta
Icons.payment()      // Icono de efectivo/pago
Icons.inventory()    // Icono de almacén
Icons.search()       // Icono de lupa (búsqueda)
Icons.refresh()      // Icono de recarga
Icons.check()        // Icono de checkmark
// ... más iconos disponibles
```

**Uso:**

```java
Button btn = new Button("Nuevo", Icons.check());
btn.getStyleClass().addAll("btn", "btn-primary");
```

---

### 4. Animations - Animaciones de Entrada/Salida

**Ubicación:** `util/Animations.java`

**Propósito:** Agregar efectos visuales suaves a la interfaz.

**Métodos principales:**

```java
// Fade in (aparición gradual)
Animations.fadeIn(node, durationMs);

// Fade out (desaparición gradual)
Animations.fadeOut(node, durationMs, onFinish);

// Cross fade (transición entre dos nodos)
Animations.crossFade(outgoing, incoming, onFinish);

// Entrada en cascada (múltiples nodos con retraso)
Animations.staggerInUp(delayMs, nodes...);

// Bounce al presionar botón
Animations.attachPressBounce(button);
```

**Uso:**

```java
// Animar entrada de página al navegar
VBox titulo = new VBox();
VBox toolbar = new HBox();
VBox tabla = new VBox();

Animations.staggerInUp(70, titulo, toolbar, tabla);
```

---

### 5. ApiEventBus - Bus de Eventos

**Ubicación:** `util/ApiEventBus.java`

**Propósito:** Notificar a otras vistas cuando hay cambios en datos.

**Métodos:**

```java
// Registrar un listener para cambios
ApiEventBus.getInstance().addListener(() -> {
    // Este código se ejecuta cuando hay cambios
    System.out.println("¡Datos actualizados!");
});

// Notificar cambios (refrescar todas las vistas)
ApiEventBus.getInstance().notifyChange();
```

---

## 💾 PATRONES DE CÓDIGO

### 1. Patrón de Servidor (Jefe de Taller)

**Ubicación:** `app/WorkshopManagerApp.java` → `view/MainView.java` → `view/ViewRegistry.java`

**Estructura:**

```java
// En ViewRegistry.java
public static Supplier<Region> get(String viewId) {
    return switch (viewId) {
        case "dashboard"   -> DashboardView::build;
        case "clientes"    -> ViewRegistry::clientesView;
        case "vehiculos"   -> ViewRegistry::vehiculosView;
        // ... más casos
        default            -> null;
    };
}

private static Region clientesView() {
    // 1. Obtener datos
    TableView<Models.Cliente> tv = PageFactory.tableOf(ApiService.clientes());
    
    // 2. Configurar columnas
    tv.getColumns().setAll(
        PageFactory.col("ID", c -> String.valueOf(c.idCliente())),
        PageFactory.col("Nombre", c -> c.nombreCompleto()),
        // ... más columnas
    );
    
    // 3. Crear página con acciones CRUD
    return PageFactory.tablePageWithActions(
        "Clientes",
        "Gestión de clientes del taller",
        tv,
        ApiService::clientes,
        () -> ClienteFormBuilder.showNewClienteDialog(),
        cliente -> ClienteFormBuilder.showEditClienteDialog(cliente),
        cliente -> ApiService.delete(ApiResource.CLIENTES, cliente.idCliente())
    );
}
```

---

### 2. Patrón FormBuilder (Para cada entidad)

**Ejemplo:** `view/forms/ClienteFormBuilder.java`

**Estructura consistente:**

```java
public final class ClienteFormBuilder {
    
    private ClienteFormBuilder() { }
    
    // Método para crear nuevo registro
    public static void showNewClienteDialog() {
        VBox formContent = buildClienteForm(null);  // Form vacío
        
        FormDialog dialog = new FormDialog(
            "Crear nuevo cliente",
            formContent,
            () -> {
                Map<String, Object> data = collectClienteData(formContent);
                try {
                    Models.Cliente result = ApiService.create(
                        ApiResource.CLIENTES,
                        data,
                        Models.Cliente.class
                    );
                    if (result != null) {
                        showSuccess("Cliente creado exitosamente (#" + result.idCliente() + ")");
                        ApiEventBus.getInstance().notifyChange();
                    } else {
                        showError("Error al crear el cliente");
                    }
                } catch (Exception ex) {
                    showError("Error: " + ex.getMessage());
                }
            }
        );
        
        dialog.show();
    }
    
    // Método para editar registro existente
    public static void showEditClienteDialog(Models.Cliente cliente) {
        VBox formContent = buildClienteForm(cliente);  // Form pre-llenado
        
        FormDialog dialog = new FormDialog(
            "Editar cliente: " + cliente.nombreCompleto(),
            formContent,
            () -> {
                Map<String, Object> data = collectClienteData(formContent);
                try {
                    Models.Cliente result = ApiService.update(
                        ApiResource.CLIENTES,
                        cliente.idCliente(),
                        data,
                        Models.Cliente.class
                    );
                    if (result != null) {
                        showSuccess("Cliente actualizado exitosamente");
                        ApiEventBus.getInstance().notifyChange();
                    } else {
                        showError("Error al actualizar el cliente");
                    }
                } catch (Exception ex) {
                    showError("Error: " + ex.getMessage());
                }
            }
        );
        
        dialog.show();
    }
    
    // Construir el formulario (con campos)
    private static VBox buildClienteForm(Models.Cliente cliente) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));
        
        // Crear campos
        TextField nombre = new TextField();
        nombre.setPromptText("Ej: Juan");
        nombre.getStyleClass().add("form-input");
        if (cliente != null) nombre.setText(cliente.nombre());
        
        // ... más campos ...
        
        // Guardar referencias para recuperar después
        form.setUserData(new Object[]{nombre, /* ... otros campos ... */});
        
        // Agregar campos a la forma
        addFieldLabel(form, "Nombre:", nombre);
        // ... más campos...
        
        return form;
    }
    
    // Recopilar datos del formulario
    private static Map<String, Object> collectClienteData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        TextField nombre = (TextField) fields[0];
        // ... recuperar otros campos ...
        
        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        // ... agregar otros campos ...
        
        return data;
    }
    
    // Utilidades para mostrar mensajes
    private static void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
```

---

## 🎨 COLORES Y TEMAS

### Archivo: `styles/base.css`

**Colores principales:**

```css
/* Colores primarios */
--primary: #007FFF;           /* Azul */
--primary-dark: #0056CC;      /* Azul oscuro */
--primary-light: #4CA3FF;     /* Azul claro */

/* Colores de acento */
--accent-purple: #9D4EDD;     /* Púrpura */
--accent-blue: #3A86FF;       /* Azul */
--accent-amber: #FB5607;      /* Ámbar/Naranja */
--accent-green: #06A77D;      /* Verde */

/* Colores de estado */
--success: #06A77D;           /* Verde (éxito) */
--warning: #FB5607;           /* Naranja (advertencia) */
--danger: #D62828;            /* Rojo (peligro) */
--info: #3A86FF;              /* Azul (información) */

/* Colores neutrales */
--light: #F5F5F5;             /* Fondo claro */
--dark: #222222;              /* Texto oscuro */
--border: #CCCCCC;            /* Bordes */
--hover: #F0F0F0;             /* Hover */
```

### Temas

**Tema Nocturno (Por defecto):**
- Fondo oscuro
- Texto claro
- Colores vibrantes para contrastar

**Tema Diurno:**
- Fondo claro
- Texto oscuro
- Colores suaves

---

## 📝 CONVENCIONES DE NOMENCLATURA

### Clases Java

```
// Vistas
NombreView.java              ✅ DashboardView, ClientesView
NombreFormBuilder.java       ✅ ClienteFormBuilder, VehiculoFormBuilder

// Componentes
NombreComponent.java         ✅ SidebarComponent, TopBarComponent

// Servicios
NombreService.java           ✅ ApiService, AuthService

// Modelos
Models.java                  ✅ Como record: Models.Cliente, Models.Vehiculo

// Utilidades
NombreUtil.java             ✅ Animations.java, ApiEventBus.java
```

### Métodos

```java
// Métodos que devuelven UI (Region/VBox/HBox)
public static Region buildXXX()
public static VBox buildXXXForm()
private static Region xxxView()

// Métodos que manejan eventos
onClick(), onEdit(), onDelete(), onNew()

// Métodos que obtienen datos
fetchXXX(), getXXX(), collectXXX()

// Métodos que muestran diálogos
showXXXDialog(), showSuccess(), showError()
```

### Variables

```java
// Componentes UI
TextField nombre;
Button submitBtn, cancelBtn;
VBox formContent, root, container;
HBox toolbar, buttons;
TableView<T> table, tv;

// Datos
Map<String, Object> data;
List<T> items;
Models.Cliente cliente;
```

---

## 📁 ESTRUCTURA DE CARPETAS

```
src/main/java/com/lossantos/workshopmanager/
│
├── app/                        # Punto de entrada
│   ├── Launcher.java          # Main
│   └── WorkshopManagerApp.java # Aplicación principal
│
├── config/                     # Configuración
│   ├── ApiConfig.java         # Configuración de API
│   ├── ApiResource.java       # Enumeración de recursos
│   └── AppTheme.java          # Temas de aplicación
│
├── model/                      # Modelos de datos
│   └── Models.java            # Records (DTOs)
│
├── service/                    # Lógica de negocios
│   ├── ApiService.java        # Cliente HTTP
│   └── MockDataProvider.java  # Datos de prueba
│
├── util/                       # Utilidades
│   ├── Animations.java        # Animaciones
│   ├── ApiEventBus.java       # Bus de eventos
│   ├── Icons.java             # Iconos SVG
│   ├── ThemeManager.java      # Gestor de temas
│   └── ...
│
└── view/                       # Interfaz de usuario
    ├── DashboardView.java     # Dashboard principal
    ├── MainView.java          # Contenedor principal
    ├── SettingsView.java      # Configuración
    ├── ViewRegistry.java      # Router de vistas
    │
    ├── components/            # Componentes reutilizables
    │   ├── FormDialog.java
    │   ├── FormFields.java
    │   ├── PageFactory.java
    │   ├── Sidebar.java
    │   ├── TopBar.java
    │   └── ...
    │
    └── forms/                 # Formularios CRUD
        ├── ClienteFormBuilder.java
        ├── VehiculoFormBuilder.java
        ├── RepuestoFormBuilder.java
        └── ProveedorFormBuilder.java
```

---

## 🚀 GUÍA PASO A PASO PARA NUEVAS INTERFACES

### Ejemplo 1: Interfaz para RECEPCIONISTA

**Paso 1: Crear la clase principal de la aplicación**

```java
// RecepcionistaApp.java
public class RecepcionistaApp extends Application {
    
    @Override
    public void start(Stage stage) {
        // Similar a WorkshopManagerApp pero para recepcionista
        RecepcionistaMainView mainView = new RecepcionistaMainView();
        Scene scene = new Scene(mainView.getRoot(), 1320, 820);
        
        ThemeManager.getInstance().register(scene);
        
        stage.setTitle("RecepcionistApp - Los Santos Customs");
        stage.setScene(scene);
        stage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
```

**Paso 2: Crear el contenedor principal (MainView)**

```java
// view/recepcionista/RecepcionistaMainView.java
public class RecepcionistaMainView {
    
    private final BorderPane root = new BorderPane();
    private final StackPane contentArea = new StackPane();
    private final TopBar topBar = new TopBar();
    private final RecepcionistaSidebar sidebar = new RecepcionistaSidebar();
    
    private final Map<String, Region> cache = new HashMap<>();
    
    public RecepcionistaMainView() {
        build();
    }
    
    public Region getRoot() {
        return root;
    }
    
    private void build() {
        root.getStyleClass().add("main-root");
        
        contentArea.getStyleClass().add("content-area");
        
        BorderPane rightSide = new BorderPane();
        rightSide.setTop(topBar);
        rightSide.setCenter(contentArea);
        
        root.setLeft(sidebar);
        root.setCenter(rightSide);
        
        sidebar.setOnNavigate(this::navigate);
        
        // Vista inicial para recepcionista
        navigate("citas");
    }
    
    private void navigate(String viewId) {
        var supplier = RecepcionistaViewRegistry.get(viewId);
        if (supplier == null) return;
        
        Region view = cache.computeIfAbsent(viewId, id -> supplier.get());
        
        topBar.setSectionTitle(titleFor(viewId));
        
        if (contentArea.getChildren().isEmpty()) {
            contentArea.getChildren().add(view);
            Animations.fadeIn(view, 350);
        } else {
            Region outgoing = (Region) contentArea.getChildren().get(0);
            Animations.crossFade(outgoing, view, () -> {
                contentArea.getChildren().setAll(view);
            });
        }
    }
    
    private String titleFor(String viewId) {
        return switch (viewId) {
            case "citas"       -> "Gestión de Citas";
            case "clientes"    -> "Clientes";
            case "vehiculos"   -> "Vehículos";
            case "telefonos"   -> "Registro de Llamadas";
            default            -> "Panel";
        };
    }
}
```

**Paso 3: Crear el Sidebar personalizado**

```java
// view/recepcionista/components/RecepcionistaSidebar.java
public class RecepcionistaSidebar extends VBox {
    
    private Runnable onLogout = () -> { };
    private Consumer<String> onNavigate = id -> { };
    
    public RecepcionistaSidebar() {
        build();
    }
    
    public void setOnNavigate(Consumer<String> handler) {
        this.onNavigate = handler;
    }
    
    public void setOnLogout(Runnable handler) {
        this.onLogout = handler;
    }
    
    private void build() {
        this.getStyleClass().add("sidebar");
        this.setPadding(new Insets(16));
        
        // Logo
        Label logo = new Label("Recepción");
        logo.getStyleClass().add("sidebar-logo");
        
        // Menú para recepcionista
        VBox menu = new VBox(8);
        menu.getStyleClass().add("sidebar-menu");
        VBox.setVgrow(menu, Priority.ALWAYS);
        
        // Item: Citas
        addMenuItem(menu, Icons.calendar(), "Citas", "citas");
        
        // Item: Clientes
        addMenuItem(menu, Icons.clients(), "Clientes", "clientes");
        
        // Item: Vehículos
        addMenuItem(menu, Icons.wrench(), "Vehículos", "vehiculos");
        
        // Item: Llamadas
        addMenuItem(menu, Icons.phone(), "Registro Llamadas", "telefonos");
        
        // Botón de logout
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("🚪 Cerrar sesión");
        logoutBtn.getStyleClass().addAll("btn", "btn-ghost");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> onLogout.run());
        
        this.getChildren().addAll(logo, menu, spacer, logoutBtn);
    }
    
    private void addMenuItem(VBox menu, SVGPath icon, String text, String id) {
        HBox item = new HBox(12);
        item.getStyleClass().add("sidebar-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12));
        
        icon.getStyleClass().add("sidebar-icon");
        Label label = new Label(text);
        label.getStyleClass().add("sidebar-label");
        
        item.getChildren().addAll(icon, label);
        item.setOnMouseClicked(e -> onNavigate.accept(id));
        
        menu.getChildren().add(item);
    }
}
```

**Paso 4: Crear ViewRegistry para recepcionista**

```java
// view/recepcionista/RecepcionistaViewRegistry.java
public final class RecepcionistaViewRegistry {
    
    private RecepcionistaViewRegistry() { }
    
    public static Supplier<Region> get(String viewId) {
        return switch (viewId) {
            case "citas"       -> RecepcionistaViewRegistry::citasView;
            case "clientes"    -> RecepcionistaViewRegistry::clientesView;
            case "vehiculos"   -> RecepcionistaViewRegistry::vehiculosView;
            case "telefonos"   -> RecepcionistaViewRegistry::llamadasView;
            default            -> null;
        };
    }
    
    // ═══════════════════════════════════════════════════════════
    // VISTA: CITAS (Principal para recepcionista)
    // ═══════════════════════════════════════════════════════════
    private static Region citasView() {
        TableView<Models.Cita> tabla = PageFactory.tableOf(ApiService.citas());
        tabla.getColumns().setAll(
            PageFactory.col("ID", c -> String.valueOf(c.idCita())),
            PageFactory.col("Vehículo", c -> c.vehiculoDescripcion()),
            PageFactory.col("Fecha/Hora", c -> c.fechaHora()),
            PageFactory.col("Estado", c -> c.estadoCita()),
            PageFactory.col("Motivo Cancelación", 
                c -> c.motivoCancelacion() == null ? "-" : c.motivoCancelacion())
        );
        
        return PageFactory.tablePageWithActions(
            "Gestión de Citas",
            "Agendar y administrar citas de clientes",
            tabla,
            ApiService::citas,
            () -> CitaFormBuilder.showNewCitaDialog(),
            cita -> CitaFormBuilder.showEditCitaDialog(cita),
            cita -> ApiService.delete(ApiResource.CITA, cita.idCita())
        );
    }
    
    // ═══════════════════════════════════════════════════════════
    // VISTA: CLIENTES (Consultable pero con menos opciones)
    // ═══════════════════════════════════════════════════════════
    private static Region clientesView() {
        TableView<Models.Cliente> tabla = PageFactory.tableOf(ApiService.clientes());
        tabla.getColumns().setAll(
            PageFactory.col("ID", c -> String.valueOf(c.idCliente())),
            PageFactory.col("Nombre", c -> c.nombreCompleto()),
            PageFactory.col("Teléfono", c -> c.telefono()),
            PageFactory.col("Correo", c -> c.correo())
        );
        
        return PageFactory.tablePage(  // Sin CRUD (solo lectura)
            "Clientes",
            "Consultar información de clientes",
            tabla,
            ApiService::clientes
        );
    }
    
    // ═══════════════════════════════════════════════════════════
    // VISTA: VEHÍCULOS (Consultable)
    // ═══════════════════════════════════════════════════════════
    private static Region vehiculosView() {
        TableView<Models.Vehiculo> tabla = PageFactory.tableOf(ApiService.vehiculos());
        tabla.getColumns().setAll(
            PageFactory.col("Placas", v -> v.placas()),
            PageFactory.col("Cliente", v -> v.clienteNombre()),
            PageFactory.col("Marca", v -> v.marca() + " " + v.modelo()),
            PageFactory.col("Color", v -> v.color()),
            PageFactory.col("Año", v -> String.valueOf(v.anio()))
        );
        
        return PageFactory.tablePage(
            "Vehículos",
            "Consultar vehículos registrados",
            tabla,
            ApiService::vehiculos
        );
    }
    
    // ═══════════════════════════════════════════════════════════
    // VISTA: REGISTRO DE LLAMADAS (Personalizada)
    // ═══════════════════════════════════════════════════════════
    private static Region llamadasView() {
        VBox root = new VBox(20);
        root.getStyleClass().add("page");
        root.setPadding(new Insets(28, 32, 32, 32));
        
        Text titulo = new Text("Registro de Llamadas");
        titulo.getStyleClass().add("page-title");
        Text subtitulo = new Text("Registrar llamadas de clientes");
        subtitulo.getStyleClass().add("page-subtitle");
        
        VBox encabezado = new VBox(4, titulo, subtitulo);
        
        // Formulario rápido para registrar llamada
        HBox formulario = new HBox(12);
        formulario.getStyleClass().add("form-quick");
        formulario.setPadding(new Insets(16));
        
        TextField cliente = new TextField();
        cliente.setPromptText("Nombre del cliente");
        cliente.setPrefWidth(250);
        
        TextField asunto = new TextField();
        asunto.setPromptText("Asunto de la llamada");
        asunto.setPrefWidth(400);
        HBox.setHgrow(asunto, Priority.ALWAYS);
        
        Button registrar = new Button("Registrar");
        registrar.getStyleClass().addAll("btn", "btn-primary");
        registrar.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Llamada Registrada");
            alert.setContentText("Llamada de " + cliente.getText() + " registrada.");
            alert.showAndWait();
            cliente.clear();
            asunto.clear();
        });
        
        formulario.getChildren().addAll(cliente, asunto, registrar);
        
        // Tabla de llamadas registradas hoy
        TableView<Object> tabla = new TableView<>();  // Placeholder
        VBox.setVgrow(tabla, Priority.ALWAYS);
        
        root.getChildren().addAll(encabezado, formulario, tabla);
        
        return root;
    }
}
```

---

### Ejemplo 2: Interfaz para JEFE DE MECÁNICO

**Estructura similar, pero enfocado en:**
- Servicios en curso
- Mecánicos disponibles
- Trabajos completados
- Reportes de eficiencia

Ver archivo separado: `JEFE_MECANICO_GUIDE.md`

---

## ✅ CHECKLIST PARA CREAR NUEVA INTERFAZ

- [ ] Crear clase principal `XxxApp.java` (extends Application)
- [ ] Crear contenedor `XxxMainView.java`
- [ ] Crear sidebar personalizado `XxxSidebar.java`
- [ ] Crear `XxxViewRegistry.java` con métodos de vista
- [ ] Para cada vista con CRUD:
  - [ ] Crear `XxxFormBuilder.java`
  - [ ] Métodos `showNewXxxDialog()` y `showEditXxxDialog()`
  - [ ] Métodos `buildXxxForm()` y `collectXxxData()`
- [ ] Registrar iconos personalizados en `Icons.java` si es necesario
- [ ] Agregar estilos CSS en `styles/` si es necesario
- [ ] Probar navegación y CRUD

---

## 🎯 CONCLUSIÓN

Este documento proporciona:
- **Arquitectura clara** para mantener consistencia
- **Patrones de código** reutilizables
- **Convenciones de nomenclatura** para que se vea profesional
- **Componentes reutilizables** que cualquiera puede usar
- **Guía paso a paso** para crear nuevas interfaces

Creado por: GitHub Copilot
Estilo: Profesional, documentado, mantenible
Objetivo: Que cualquier programador pueda extender el sistema

