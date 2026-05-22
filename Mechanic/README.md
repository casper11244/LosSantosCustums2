# Mechanic — Interfaz del Mecánico · Los Santos Customs

Interfaz de escritorio (JavaFX) para el **rol Mecánico** del sistema de gestión
de taller **WorkshopManager** de *Los Santos Customs*.

> **Estado del proyecto:** interfaz **conectada a la API REST**. La capa
> `service` realiza peticiones HTTP reales (GET/POST/PATCH/DELETE) contra la
> API de Santos Customs. Si el servidor no responde, las lecturas usan datos
> simulados de respaldo para que la interfaz nunca quede en blanco.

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

## 🔌 Conexión con la API

La interfaz **ya se conecta** a la API REST de Santos Customs. Toda la lógica
de datos pasa por `ApiService`, que ahora ejecuta llamadas HTTP reales a
través de `ApiHttpClient` (cliente `java.net.http.HttpClient` + Jackson).

Arquitectura de la capa de datos:

| Clase            | Responsabilidad |
|------------------|-----------------|
| `ApiHttpClient`  | Peticiones HTTP (GET/POST/PATCH/DELETE), Basic Auth, errores |
| `ApiMapper`      | Traduce el JSON de la API a los `record` del dominio |
| `ApiService`     | Fachada que consumen las vistas (lectura + escritura) |
| `MockDataProvider` | Datos simulados de respaldo si el servidor no responde |

Operaciones de escritura del rol Mecánico conectadas:

- **Servicios** — `PATCH /api/servicio/{id}`: actualiza estado, fecha de
  entrega y observaciones. El nombre del estado se traduce al campo numérico
  `idEstadoServicio` consultando `/api/estado-servicio`.
- **Mano de Obra** — `POST/PATCH/DELETE /api/detalle-servicio`.
- **Repuestos Usados** — `POST/PATCH/DELETE /api/detalle-repuesto`.
- **Perfil** — `PATCH /api/mecanico/{id}`: actualiza la disponibilidad.

Configuración desde la pantalla de **Ajustes** (se persiste sola):

1. **Servidor (IP:PUERTO)** — ej. `localhost:8080`. La URL de cada recurso se
   arma automáticamente: `http://{IP}:{PUERTO}/api/{recurso}`.
2. **ID del mecánico** — identifica al mecánico de la sesión; filtra "Mis
   Servicios" y carga el perfil correcto.
3. **Basic Auth** — usuario y contraseña enviados en cada petición.

Para volver al modo sin servidor (datos simulados), poner
`USE_MOCK_DATA = true` en `config/ApiConfig.java`.

Endpoints usados por el rol Mecánico:
`/api/servicio`, `/api/detalle-servicio`, `/api/detalle-repuesto`,
`/api/repuesto`, `/api/vehiculo`, `/api/cita`, `/api/mecanico`,
`/api/estado-servicio`.

---

*Los Santos Customs — Equipo de Desarrollo · v2.0.0*
