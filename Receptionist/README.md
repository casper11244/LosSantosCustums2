# Receptionist — Interfaz de Recepción · Los Santos Customs

Interfaz de escritorio (JavaFX) para el **rol Recepcionista** del sistema de
gestión de taller **WorkshopManager** de *Los Santos Customs*.

> **Estado del proyecto:** únicamente **interfaz**. La aplicación funciona con
> datos simulados (mock). Los paquetes `service` y `config` ya están preparados
> para conectarse a la API REST en el futuro sin reescribir las vistas.

---

## 🧰 Tecnologías

| Componente   | Versión   |
|--------------|-----------|
| Java         | 21        |
| JavaFX       | 21.0.2    |
| Jackson      | 2.17.1    |
| Maven        | 3.9+      |

---

## ▶️ Cómo ejecutar

Desde la raíz del proyecto (`Receptionist/`):

```bash
mvn clean javafx:run
```

Maven descargará JavaFX y Jackson automáticamente. La clase de arranque es
`com.lossantos.receptionist.app.Launcher`.

---

## 🎨 Apariencia

La interfaz comparte el sistema visual de WorkshopManager: misma base de
estilos, mismos componentes y animaciones.

- **7 temas** seleccionables en caliente desde *Ajustes*: Nocturno (por
  defecto), Blanco, Midnight Purple, Chrome Gray, Sunset Los Santos, Emerald
  Cash y Blood Red.
- **Sidebar** con logo, grupos de navegación desplegables y tarjeta de usuario.
- **Topbar** con indicador de servidor y notificaciones.
- **Dashboard** con tarjetas KPI de la recepción.
- **Animaciones** modernas: entradas en cascada, glow al hover, crossfade
  entre vistas.

El tema y demás preferencias se **persisten** con `java.util.prefs.Preferences`.

---

## 🛎️ Alcance del rol Recepcionista

El recepcionista es la cara del taller: atiende al cliente, registra su
vehículo, agenda las citas y gestiona los cobros. Solo ve y opera los recursos
de la API relacionados con esa atención:

| Sección             | Permiso        | Endpoint API |
|---------------------|----------------|--------------|
| **Panel de Resumen**| Lectura        | — |
| **Clientes**        | Alta + edición + consulta | `/api/clientes` |
| **Vehículos**       | Alta + edición + consulta | `/api/vehiculos` |
| **Citas**           | Agendar + reprogramar + cancelar | `/api/cita` |
| **Servicios**       | Solo lectura   | `/api/servicio` |
| **Pagos**           | Alta + edición + consulta | `/api/pago` |
| **Facturación**     | Generar + consulta | `/api/facturacion` |
| **Mi Perfil**       | Solo lectura   | — |
| **Ajustes**         | Configuración  | — |

**Queda fuera del alcance del recepcionista** (no aparece en la interfaz):
detalle de servicio / mano de obra, detalle de repuesto, repuestos e
inventario, proveedores, categorías, movimientos de inventario, mecánicos,
empleados, roles, talleres, autenticación y los catálogos administrativos.

---

## 📂 Estructura del proyecto

```
Receptionist/
├── pom.xml
└── src/main/
    ├── java/com/lossantos/receptionist/
    │   ├── app/          → Launcher y clase Application
    │   ├── config/       → ApiConfig, ApiResource, AppTheme
    │   ├── model/        → Records del dominio (Models)
    │   ├── service/      → Capa de servicio (lista para la API)
    │   │   ├── ApiService.java        → fachada de datos
    │   │   └── MockDataProvider.java  → datos simulados
    │   ├── util/         → Icons, Animations, ApiEventBus, ThemeManager
    │   └── view/
    │       ├── components/  → PageFactory, ReceptionistSidebar, NavGroup,
    │       │                  NavItem, StatCard, TopBar, FormDialog…
    │       ├── forms/       → ClienteFormBuilder, VehiculoFormBuilder,
    │       │                  CitaFormBuilder, PagoFormBuilder,
    │       │                  FacturacionFormBuilder
    │       ├── DashboardView, ProfileView, SettingsView
    │       └── ReceptionistMainView, ReceptionistViewRegistry
    └── resources/com/lossantos/receptionist/
        ├── images/logo.png
        └── styles/
            ├── base.css            → estructura común
            └── themes/             → 7 temas (-c-* variables)
```

---

## 🔌 Conexión futura con la API

La interfaz **no se conecta** todavía. Toda la lógica de datos pasa por
`ApiService`, que hoy devuelve los datos de `MockDataProvider`.

Para activar la API real cuando esté disponible:

1. En `config/ApiConfig.java`, cambiar `USE_MOCK_DATA` a `false`.
2. Implementar las llamadas HTTP dentro de `ApiService` (los métodos
   `create`, `update` y `delete` ya están esbozados y documentados).
3. La conexión (IP:PUERTO), el esquema, el prefijo y las credenciales se
   configuran desde la pantalla de **Ajustes** y se persisten solos. La URL de
   cada recurso se construye automáticamente: `http://{IP}:{PUERTO}/api/{recurso}`.

Las vistas **no requieren cambios**: consumen `ApiService`, no la fuente de datos.

Endpoints previstos para el rol (de la colección Postman):
`/api/clientes` (incl. `registro-completo`), `/api/vehiculos`, `/api/cita`,
`/api/servicio`, `/api/pago`, `/api/facturacion`.

---

*Los Santos Customs — Equipo de Desarrollo · v1.0.0*
