# 📋 Guía de CRUD - Nuevas Funcionalidades

He implementado **funcionalidad CRUD completa** (Crear, Leer, Actualizar, Eliminar) en tu aplicación WorkshopManager. Aquí te muestro qué se agregó y cómo usarlo.

## ✨ Cambios Realizados

### 1. **Extensión de ApiService** 
Agregué tres métodos genéricos para operaciones HTTP:
- `create()` - POST para crear registros
- `update()` - PATCH para editar existentes
- `delete()` - DELETE para eliminar

**Ubicación:** `src/main/java/com/lossantos/workshopmanager/service/ApiService.java`

### 2. **Componentes de Formularios**
Creé componentes reutilizables para formularios:
- `FormDialog.java` - Diálogo genérico para formularios
- `FormFields.java` - Utilidades para crear campos consistentes

**Ubicación:** `src/main/java/com/lossantos/workshopmanager/view/components/`

### 3. **Builders de Formularios (Ejemplos Implementados)**
Para cada entidad, hay un builder que proporciona interfaces para crear/editar:

- **ClienteFormBuilder** - Crear/Editar Clientes ✅
- **VehiculoFormBuilder** - Crear/Editar Vehículos ✅
- **RepuestoFormBuilder** - Crear/Editar Repuestos ✅
- **ProveedorFormBuilder** - Crear/Editar Proveedores ✅

**Ubicación:** `src/main/java/com/lossantos/workshopmanager/view/forms/`

### 4. **Modificaciones a PageFactory**
Ahora las tablas tienen:
- Botón "Nuevo registro" que abre formulario de creación
- Columna "Acciones" con botones **Editar** y **Eliminar**
- Confirmación antes de eliminar

**Ubicación:** `src/main/java/com/lossantos/workshopmanager/view/components/PageFactory.java`

### 5. **Integración en ViewRegistry**
Las vistas de Clientes, Vehículos, Repuestos y Proveedores ya tienen acciones CRUD integradas:

**Ubicación:** `src/main/java/com/lossantos/workshopmanager/view/ViewRegistry.java`

---

## 🚀 Cómo Usar

### Para Clientes:
1. Ir a la sección "Clientes"
2. Hacer clic en "Nuevo registro" → Abre formulario para crear cliente
3. Hacer clic en botón "Editar" en la tabla → Abre formulario para editar
4. Hacer clic en botón "Eliminar" → Pide confirmación y elimina

### Para Vehículos:
Mismo proceso que Clientes... En la sección "Vehiculos"

### Para Repuestos:
Mismo proceso... En la sección "Inventario / Repuestos"

### Para Proveedores:
Mismo proceso... En la sección "Proveedores"

---

## 🔧 Crear Formularios para Otras Entidades

El patrón es muy simple. Aquí te muestro cómo crear un formulario para **Citas** (como ejemplo):

### Paso 1: Crear CitaFormBuilder.java

```java
package com.lossantos.workshopmanager.view.forms;

import com.lossantos.workshopmanager.config.ApiResource;
import com.lossantos.workshopmanager.model.Models;
import com.lossantos.workshopmanager.service.ApiService;
import com.lossantos.workshopmanager.view.components.FormDialog;
import com.lossantos.workshopmanager.util.ApiEventBus;
import javafx.geometry.Insets;
import javafx.scene.control.DateTimePickerBuilders;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public final class CitaFormBuilder {

    private CitaFormBuilder() { }

    public static void showNewCitaDialog() {
        VBox formContent = buildCitaForm(null);
        
        FormDialog dialog = new FormDialog("Crear nueva cita", formContent, () -> {
            Map<String, Object> data = collectCitaData(formContent);
            
            try {
                Models.Cita result = ApiService.create(
                        ApiResource.CITA,
                        data,
                        Models.Cita.class
                );
                if (result != null) {
                    showSuccess("Cita creada exitosamente (#" + result.idCita() + ")");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al crear la cita");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });
        
        dialog.show();
    }

    public static void showEditCitaDialog(Models.Cita cita) {
        VBox formContent = buildCitaForm(cita);
        
        FormDialog dialog = new FormDialog("Editar cita", formContent, () -> {
            Map<String, Object> data = collectCitaData(formContent);
            
            try {
                Models.Cita result = ApiService.update(
                        ApiResource.CITA,
                        cita.idCita(),
                        data,
                        Models.Cita.class
                );
                if (result != null) {
                    showSuccess("Cita actualizada exitosamente");
                    ApiEventBus.getInstance().notifyChange();
                } else {
                    showError("Error al actualizar la cita");
                }
            } catch (Exception ex) {
                showError("Error: " + ex.getMessage());
            }
        });
        
        dialog.show();
    }

    private static VBox buildCitaForm(Models.Cita cita) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(12));

        // AQUI AGREGAS TUS CAMPOS
        // Ejemplo con Spinner para ID Vehiculo:
        Spinner<Integer> idVehiculo = new Spinner<>(1, 9999, 1);
        idVehiculo.getStyleClass().add("form-input");
        if (cita != null) idVehiculo.getValueFactory().setValue(cita.idVehiculo());

        // Guarda referencias a los campos
        form.setUserData(new Object[]{idVehiculo});

        javafx.scene.control.Label label = new javafx.scene.control.Label("ID Vehículo:");
        label.getStyleClass().add("form-label");
        form.getChildren().addAll(label, idVehiculo);

        return form;
    }

    private static Map<String, Object> collectCitaData(VBox form) {
        Object[] fields = (Object[]) form.getUserData();
        Spinner<Integer> idVehiculo = (Spinner<Integer>) fields[0];

        Map<String, Object> data = new HashMap<>();
        data.put("idVehiculo", idVehiculo.getValue());
        // Agrega más campos aquí...

        return data;
    }

    private static void showSuccess(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showError(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
```

### Paso 2: Integrar en ViewRegistry

Busca el método `citasView()` en ViewRegistry y reemplázalo:

```java
private static Region citasView() {
    TableView<com.lossantos.workshopmanager.model.Models.Cita> tv =
            PageFactory.tableOf(ApiService.citas());
    tv.getColumns().setAll(
            PageFactory.col("ID", c -> String.valueOf(c.idCita())),
            PageFactory.col("Vehiculo", c -> c.vehiculoDescripcion()),
            PageFactory.col("Fecha / Hora", c -> c.fechaHora()),
            PageFactory.col("Estado", c -> c.estadoCita()),
            PageFactory.col("Motivo cancelacion",
                    c -> c.motivoCancelacion() == null ? "-" : c.motivoCancelacion())
    );
    return PageFactory.tablePageWithActions("Citas",
            "Agenda de citas del taller", tv, com.lossantos.workshopmanager.service.ApiService::citas,
            () -> com.lossantos.workshopmanager.view.forms.CitaFormBuilder.showNewCitaDialog(),
            cita -> com.lossantos.workshopmanager.view.forms.CitaFormBuilder.showEditCitaDialog(cita),
            cita -> ApiService.delete(ApiResource.CITA, cita.idCita())
    );
}
```

---

## 📊 Arquitectura

```
ApiService (métodos genéricos)
    ↓
FormBuilder (ClienteFormBuilder, VehiculoFormBuilder, etc.)
    ↓
FormDialog (diálogo genérico)
    ↓
PageFactory (tabla + botones)
    ↓
ViewRegistry (integración en vistas)
```

---

## 🔑 Puntos Clave

1. **ApiService.create()** - Serializa el Map a JSON y hace POST
2. **ApiService.update()** - Serializa el Map a JSON y hace PATCH
3. **ApiService.delete()** - Hace DELETE y retorna boolean
4. **FormDialog** - Maneja El diálogo modal con Guardar/Cancelar
5. **PageFactory.tablePageWithActions()** - Agrega botones de acción a la tabla
6. **ApiEventBus.notifyChange()** - Refrescar todas las vistas después de cambios

---

## ✅ Entidades Procesadas

| Entidad | Estado |
|---------|--------|
| Clientes | ✅ Completo |
| Vehículos | ✅ Completo |
| Repuestos | ✅ Completo |
| Proveedores | ✅ Completo |
| Citas | ⚠️ Pendiente (sigue el patrón arriba) |
| Servicios | ⚠️ Pendiente (sigue el patrón arriba) |
| Empleados | ⚠️ Pendiente (sigue el patrón arriba) |
| Pagos | ⚠️ Pendiente (sigue el patrón arriba) |
| Facturación | ⚠️ Pendiente (sigue el patrón arriba) |
| etc. | ⚠️ Pendiente |

**Para las pendientes, simplemente replicate el mismo código patrón, solo cambiando:**
- El nombre de la clase (CitaFormBuilder, ServicioFormBuilder, etc.)
- Los campos del formulario según la entidad
- El ApiResource correcto (CITA, SERVICIO, etc.)

---

## 🐛 Troubleshooting

### Error: "Cannot find symbol ApiResource"
→ Asegúrate de tener el import en ViewRegistry y en los FormBuilder

### Error: "classNotFoundException en FormDialog"
→ Asegúrate de que FormDialog esté en `view.components`

### Los cambios no se reflejan en la tabla después de guardar
→ Asegúrate de que la llamada a `ApiEventBus.getInstance().notifyChange()` esté en cada FormBuilder

---

## 📝 Tareas Pendientes para Completar Sistema

1. ✅ Agregar método create() a ApiService
2. ✅ Agregar método update() a ApiService
3. ✅ Agregar método delete() a ApiService
4. ✅ Crear FormDialog genérico
5. ✅ Integrar Clientes con CRUD
6. ✅ Integrar Vehículos con CRUD
7. ✅ Integrar Repuestos con CRUD
8. ✅ Integrar Proveedores con CRUD
9. ⏳ Integrar Citas con CRUD (patrón listo)
10. ⏳ Integrar Servicios con CRUD (patrón listo)
11. ⏳ Integrar Empleados con CRUD (patrón listo)
12. ⏳ Integrar Pagos con CRUD (patrón listo)
13. ⏳ Integrar Facturación con CRUD (patrón listo)
14. ⏳ Integrar Talleres con CRUD (patrón listo)
15. ⏳ Integrar Mecánicos con CRUD (patrón listo)

---

¡El sistema CRUD está listo para usar! Solo sigue el patrón para las otras entidades. 🎉

