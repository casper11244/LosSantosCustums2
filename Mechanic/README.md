# Mechanic — Interfaz del Mecánico · Los Santos Customs

Interfaz de escritorio (JavaFX) para el **rol Mecánico** del sistema de gestión
de taller **WorkshopManager** de *Los Santos Customs*.

> **Estado del proyecto:** únicamente **interfaz**. La aplicación funciona con
> datos simulados (mock). El paquete `service` y `config` ya están preparados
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

Desde la raíz del proyecto (`mechanic-app/`):

```bash
mvn clean javafx:run
```

Maven descargará JavaFX y Jackson automáticamente. La clase de arranque es
`com.lossantos.mechanic.app.Launcher`.

---

## 🎨 Apariencia

La interfaz está alineada visualmente con WorkshopManager: misma base de
estilos, mismos componentes y animaciones.

- **7 temas** seleccionables en caliente desde *Ajustes*: Nocturno (por
  defecto), Blanco, Midnight Purple, Chrome Gray, Sunset Los Santos, Emerald
  Cash y Blood Red.
- **Sidebar** con logo, grupos de navegación desplegables (acordeón) y tarjeta
  de usuario.
- **Topbar** con indicador de servidor (punto de estado animado) y
  notificaciones.
- **Dashboard** con tarjetas KPI (StatCard) e iconos.
- **Animaciones** modernas: entradas en cascada, glow al pasar el cursor,
  transición crossfade entre vistas, pulso de estado.

El tema y demás preferencias se **persisten** automáticamente con
`java.util.prefs.Preferences`.

---

## 👨‍🔧 Alcance del rol Mecánico

El mecánico **solo** ve y gestiona lo que le corresponde según la colección de
la API. Las secciones disponibles son:

| Sección             | Permiso        | Descripción |
|---------------------|----------------|-------------|
| **Panel de Resumen**| Lectura        | KPIs de su carga de trabajo. |
| **Mis Servicios**   | Lectura + acción | Trabajos asignados a él; puede **actualizar el estado**. |
| **Vehículos**       | Solo lectura   | Qué carro repara y **de quién es**. |
| **Citas**           | Solo lectura   | Cuándo entra cada vehículo al taller. |
| **Mano de Obra**    | Lectura + alta/edición | Registro del trabajo realizado (detalle de servicio). |
| **Repuestos Usados**| Lectura + alta/edición | Refacciones aplicadas en cada servicio. |
| **Inventario**      | Solo lectura   | Consulta del stock de repuestos. |
| **Mi Perfil**       | Lectura + disponibilidad | Sus datos y conmutador de disponibilidad. |
| **Ajustes**         | Configuración  | Tema, conexión a la API, credenciales y endpoints. |

**Queda fuera del alcance del mecánico** (no aparece en la interfaz): clientes y
datos fiscales, pagos, facturación, proveedores, empleados, roles, autenticación,
talleres, categorías y movimientos de inventario.

---

## 📂 Estructura del proyecto

```
mechanic-app/
├── pom.xml
└── src/main/
    ├── java/com/lossantos/mechanic/
    │   ├── app/          → Launcher y clase Application
    │   ├── config/       → ApiConfig, ApiResource, AppTheme
    │   ├── model/        → Records del dominio (Models)
    │   ├── service/      → Capa de servicio (lista para la API)
    │   │   ├── ApiService.java        → fachada de datos
    │   │   └── MockDataProvider.java  → datos simulados
    │   ├── util/         → Icons, Animations, ApiEventBus, ThemeManager
    │   └── view/
    │       ├── components/  → PageFactory, MechanicSidebar, NavGroup,
    │       │                  NavItem, StatCard, TopBar, FormDialog…
    │       ├── forms/       → Constructores de formularios
    │       ├── DashboardView, ProfileView, SettingsView
    │       └── MechanicMainView, MechanicViewRegistry
    └── resources/com/lossantos/mechanic/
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
`/api/servicio`, `/api/detalle-servicio`, `/api/detalle-repuesto`,
`/api/repuesto`, `/api/vehiculos`, `/api/cita`, `/api/mecanico`.

---

*Los Santos Customs — Equipo de Desarrollo · v2.0.0*
