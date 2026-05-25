package com.lossantos.receptionist.view.forms;

import com.lossantos.receptionist.config.ApiResource;
import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.service.ApiService;
import com.lossantos.receptionist.util.ApiEventBus;
import com.lossantos.receptionist.view.components.FormDialog;
import com.lossantos.receptionist.view.components.FormFields;
import com.lossantos.receptionist.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Constructor de formularios para las <b>Citas</b> del taller. */
public final class CitaFormBuilder {

    private CitaFormBuilder() { }

    public static void showNewDialog() {
        VBox form = buildForm(null);
        FormDialog dialog = new FormDialog("Agendar cita", form, () -> {
            try {
                ApiService.create(
                        ApiResource.CITA, collectData(form), Models.Cita.class);
                Notifier.success("Cita agendada.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    public static void showEditDialog(Models.Cita cita) {
        VBox form = buildForm(cita);
        FormDialog dialog = new FormDialog("Editar cita #" + cita.idCita(), form, () -> {
            try {
                ApiService.update(ApiResource.CITA, cita.idCita(),
                        collectData(form), Models.Cita.class);
                Notifier.success("Cita actualizada.");
                ApiEventBus.getInstance().notifyChange();
                return true;
            } catch (RuntimeException ex) {
                Notifier.error(ex.getMessage());
                return false;
            }
        });
        dialog.show();
    }

    private static VBox buildForm(Models.Cita cita) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        List<Models.Vehiculo> vehiculos = ApiService.vehiculos();
        ComboBox<Models.Vehiculo> vehiculoCombo = FormFields.comboBox(vehiculos, null);
        vehiculoCombo.setConverter(vehiculoConverter());
        if (cita != null) {
            vehiculos.stream().filter(v -> v.idVehiculo() == cita.idVehiculo())
                    .findFirst().ifPresent(v -> vehiculoCombo.getSelectionModel().select(v));
        }

        TextField fechaHora = FormFields.textField("Fecha y hora",
                "Formato API: 2025-06-15T10:00:00",
                cita != null ? cita.fechaHora() : null);

        List<Models.CatalogoItem> estados = ApiService.catalogoEstadosCita();
        List<Models.CatalogoItem> talleres = ApiService.catalogoTalleres();
        ComboBox<Models.CatalogoItem> estadoCombo = FormFields.comboBox(estados, null);
        ComboBox<Models.CatalogoItem> tallerCombo = FormFields.comboBox(talleres, null);
        seleccionarCatalogo(estadoCombo, estados,
                cita != null ? cita.idEstadoCita() : 1);
        seleccionarCatalogo(tallerCombo, talleres,
                cita != null ? cita.idTaller() : 1);

        TextField motivo = FormFields.textField("Motivo de cancelacion", "Solo si se cancela la cita",
                cita != null ? cita.motivoCancelacion() : null);

        form.setUserData(new Object[]{vehiculoCombo, fechaHora, estadoCombo, tallerCombo, motivo});

        FormFields.addField(form, "Vehiculo:", vehiculoCombo);
        FormFields.addField(form, "Fecha y hora:", fechaHora);
        FormFields.addField(form, "Estado de la cita:", estadoCombo);
        FormFields.addField(form, "Taller:", tallerCombo);
        FormFields.addField(form, "Motivo de cancelacion:", motivo);
        return form;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        ComboBox<Models.Vehiculo> vehiculoCombo = (ComboBox<Models.Vehiculo>) f[0];
        TextField fechaHora = (TextField) f[1];
        ComboBox<Models.CatalogoItem> estadoCombo = (ComboBox<Models.CatalogoItem>) f[2];
        ComboBox<Models.CatalogoItem> tallerCombo = (ComboBox<Models.CatalogoItem>) f[3];
        TextField motivo = (TextField) f[4];

        Models.Vehiculo vehiculo = vehiculoCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem estado = estadoCombo.getSelectionModel().getSelectedItem();
        Models.CatalogoItem taller = tallerCombo.getSelectionModel().getSelectedItem();
        Map<String, Object> data = new HashMap<>();
        data.put("idVehiculo", vehiculo != null ? vehiculo.idVehiculo() : null);
        data.put("fechaHora", text(fechaHora));
        data.put("motivoCancelacion", text(motivo).isBlank() ? null : text(motivo));
        data.put("idEstadoCita", estado != null ? estado.id() : null);
        data.put("idTaller", taller != null ? taller.id() : null);
        return data;
    }

    private static void seleccionarCatalogo(
            ComboBox<Models.CatalogoItem> combo,
            List<Models.CatalogoItem> items,
            Integer id) {
        if (id == null || id <= 0) {
            return;
        }
        items.stream()
                .filter(c -> c.id() == id)
                .findFirst()
                .ifPresent(c -> combo.getSelectionModel().select(c));
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static Integer parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (Exception ex) { return null; }
    }

    private static javafx.util.StringConverter<Models.Vehiculo> vehiculoConverter() {
        return new javafx.util.StringConverter<>() {
            @Override public String toString(Models.Vehiculo v) {
                return v == null ? "" : v.descripcion() + " - " + v.placas()
                        + " (" + v.clienteNombre() + ")";
            }
            @Override public Models.Vehiculo fromString(String string) { return null; }
        };
    }
}
