# Warehouse — Interfaz de Almacén · Los Santos Customs

Interfaz de escritorio (JavaFX) para el **rol Almacén** del sistema de gestión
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

Desde la raíz del proyecto (`Warehouse/`):

```bash
mvn clean javafx:run
```

Maven descargará JavaFX y Jackson automáticamente. La clase de arranque es
`com.lossantos.warehouse.app.Launcher`.

---

## 🎨 Apariencia

La interfaz comparte el sistema visual de WorkshopManager: misma base de
estilos, mismos componentes y animaciones.

- **7 temas** seleccionables en caliente desde *Ajustes*: Nocturno (por
  defecto), Blanco, Midnight Purple, Chrome Gray, Sunset Los Santos, Emerald
  Cash y Blood Red.
- **Sidebar** con logo, grupos de navegación desplegables y tarjeta de usuario.
- **Topbar** con indicador de servidor y notificaciones.
- **Dashboard** con tarjetas KPI del inventario.
- **Animaciones** modernas: entradas en cascada, glow al hover, crossfade
  entre vistas.

El tema y demás preferencias se **persisten** con `java.util.prefs.Preferences`.

---

## 📦 Alcance del rol Almacén

El almacenista gestiona el **inventario físico** del taller. Solo ve y opera
los recursos de la API relacionados con las refacciones, su abastecimiento y
su control de existencias:

| Sección                  | Permiso        | Endpoint API |
|---------------------------|----------------|--------------|
| **Panel de Resumen**      | Lectura        | — |
| **Repuestos**             | Alta + edición + consulta | `/api/repuesto` |
| **Categorías**            | Alta + edición + consulta | `/api/categoria` |
| **Movimientos**           | Alta + consulta | `/api/movimiento-inventario` |
| **Historial**             | Solo lectura   | `/api/historial-inventario` |
| **Proveedores**           | Alta + edición + consulta | `/api/proveedor` |
| **Mi Perfil**             | Solo lectura   | — |
| **Ajustes**               | Configuración  | — |

**Queda fuera del alcance del almacén** (no aparece en la interfaz): clientes,
vehículos, citas, servicios, detalle de servicio, mecánicos, empleados, pagos,
facturación, talleres, autenticación, roles y los catálogos no relacionados
con el inventario (marcas, modelos, catálogos geográficos).

---

## 📂 Estructura del proyecto

```
Warehouse/
├── pom.xml
└── src/main/
    ├── java/com/lossantos/warehouse/
    │   ├── app/          → Launcher y clase Application
    │   ├── config/       → ApiConfig, ApiResource, AppTheme
    │   ├── model/        → Records del dominio (Models)
    │   ├── service/      → Capa de servicio (lista para la API)
    │   │   ├── ApiService.java        → fachada de datos
    │   │   └── MockDataProvider.java  → datos simulados
    │   ├── util/         → Icons, Animations, ApiEventBus, ThemeManager
    │   └── view/
    │       ├── components/  → PageFactory, WarehouseSidebar, NavGroup,
    │       │                  NavItem, StatCard, TopBar, FormDialog…
    │       ├── forms/       → RepuestoFormBuilder, ProveedorFormBuilder,
    │       │                  CategoriaFormBuilder, MovimientoFormBuilder
    │       ├── DashboardView, ProfileView, SettingsView
    │       └── WarehouseMainView, WarehouseViewRegistry
    └── resources/com/lossantos/warehouse/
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

Configuración desde la pantalla de **Ajustes** (se persiste sola):

1. **Servidor (IP:PUERTO)** — ej. `localhost:8080`. La URL de cada recurso se
   arma automáticamente: `http://{IP}:{PUERTO}/api/{recurso}`.
2. **ID del taller** — la API exige `idTaller` al crear repuestos,
   proveedores y movimientos; aquí se define el taller del almacén.
3. **Basic Auth** — usuario y contraseña enviados en cada petición.

Para volver al modo sin servidor (datos simulados), poner
`USE_MOCK_DATA = true` en `config/ApiConfig.java`.

Endpoints usados por el rol Almacén:
`/api/repuesto`, `/api/proveedor`, `/api/categoria`,
`/api/movimiento-inventario`, `/api/historial-inventario`.

---

*Los Santos Customs — Equipo de Desarrollo · v1.0.0*
