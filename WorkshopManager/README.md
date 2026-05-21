# WorkshopManager — Los Santos Customs

Sistema de gestión para taller mecánico. Interfaz de escritorio en **JavaFX**
con temática de *Los Santos Customs* (GTA V), pensada para el **Jefe de Taller**
(acceso total, sin pantalla de login).

> ⚠️ **Esta entrega es PURA INTERFAZ.** La aplicación no se conecta a la API:
> todas las tablas se alimentan de datos de muestra. La conexión real se integra
> después usando la clase `ApiConfig`.

---

## ✨ Características

- **Dashboard** con KPIs (clientes, citas, servicios, ingresos), actividad
  reciente y alertas de inventario.
- **Menú lateral desplegable** con grupos colapsables (Taller, Inventario,
  Finanzas, Personal, Catálogos) — el jefe de taller tiene acceso a **todos**
  los módulos de la API.
- **Botón de Cerrar Sesión** (por ahora solo cierra la aplicación).
- **Apartado de Ajustes** muy completo:
  - **Apariencia:** 7 temas (Nocturno, Blanco, Midnight Purple, Chrome Gray,
    Sunset Los Santos, Emerald Cash, Blood Red), cambiables en caliente.
  - **Conexión:** se captura solo la **IP:PUERTO** (por defecto
    `192.168.191.15:8080`) y el software arma la URL completa automáticamente
    (`http://192.168.191.15:8080/api/clientes`). También configurable el
    esquema (`http`/`https`) y el prefijo (`/api`).
  - **Seguridad:** credenciales **HTTP Basic Auth** (usuario / contraseña).
  - **Endpoints manuales:** override de la URL de cada uno de los 33 recursos
    de la API por si alguna ruta cambia.
- **Animaciones modernas:** entradas en cascada, *crossfade* entre vistas,
  *glow* neón en hover, pulsos, *bounce* al hacer clic.
- El **logo de Los Santos Customs** aparece en la esquina superior del menú.
- Toda la configuración se persiste con `java.util.prefs.Preferences`
  (no requiere base de datos).

---

## 🗂️ Estructura del proyecto

```
WorkshopManager/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/lossantos/workshopmanager/
    │       ├── app/          → Launcher + clase Application
    │       ├── config/       → ApiConfig, ApiResource, AppTheme
    │       ├── model/        → DTOs (Models) basados en la API
    │       ├── service/      → MockDataProvider (datos de muestra)
    │       ├── util/         → Animations, Icons, ThemeManager
    │       └── view/
    │           ├── DashboardView, SettingsView, MainView, ViewRegistry
    │           └── components/ → Sidebar, TopBar, NavItem, NavGroup,
    │                             StatCard, PageFactory
    └── resources/com/lossantos/workshopmanager/
        ├── images/logo.png
        └── styles/
            ├── base.css
            └── themes/  → 7 archivos theme-*.css
```

---

## 🚀 Cómo ejecutar

Requisitos: **JDK 17+** y **Maven 3.8+**.

```bash
# Compilar y ejecutar
mvn clean javafx:run

# O generar el JAR ejecutable (fat-jar)
mvn clean package
java -jar target/workshop-manager-1.0.0.jar
```

> Maven descarga automáticamente JavaFX 21 y Jackson la primera vez.

---

## 🔌 Conexión futura a la API

La API **SantosCustoms** (33 endpoints) se describe en el archivo
`POSTMAN_COLLECTION`. Para integrarla:

1. Crear una clase `ApiClient` en el paquete `service`.
2. Usar `ApiConfig.getInstance().resolveEndpoint("clientes")` para obtener la
   URL y `getBasicAuthHeader()` para la autenticación.
3. Sustituir las llamadas a `MockDataProvider` por llamadas reales con
   `java.net.http.HttpClient` + Jackson.

La capa de configuración y los modelos ya están listos para ese paso.
