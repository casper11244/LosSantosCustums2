package com.lossantos.warehouse.view.forms;

import com.lossantos.warehouse.config.ApiResource;
import com.lossantos.warehouse.model.Models;
import com.lossantos.warehouse.service.ApiService;
import com.lossantos.warehouse.util.ApiEventBus;
import com.lossantos.warehouse.view.components.FormDialog;
import com.lossantos.warehouse.view.components.FormFields;
import com.lossantos.warehouse.view.components.Notifier;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Constructor de formularios para los <b>Repuestos</b> del inventario.
 *
 * <p>Permite al almacenista dar de alta o editar una refaccion: nombre,
 * marca, precio, stock, codigo de fabricante, proveedor, categoria y stock
 * minimo. Sigue el patron FormBuilder de la guia de arquitectura.</p>
 *
 * <p><b>Nota:</b> mientras la API no este conectada, el guardado solo muestra
 * una confirmacion y notifica al bus de eventos.</p>
 *
 * @author Los Santos Customs - Equipo de Desarrollo
 * @version 1.0.0
 */
public final class RepuestoFormBuilder {

    private RepuestoFormBuilder() {
        // Clase de utilidad, no instanciable
    }

    /**
     * Muestra el dialogo para registrar un repuesto nuevo.
     */
    public static void showNewDialog() {
        VBox form = buildForm(null);

        FormDialog dialog = new FormDialog(
                "Registrar repuesto",
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    Models.Repuesto result = ApiService.create(
                            ApiResource.REPUESTO,
                            data,
                            Models.Repuesto.class);
                    if (result != null) {
                        Notifier.success("Repuesto registrado.");
                    } else {
                        Notifier.info("Modo solo interfaz",
                                "El repuesto se capturo correctamente. "
                                + "Se enviara al servidor cuando la API "
                                + "este conectada.");
                    }
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Muestra el dialogo para editar un repuesto existente.
     *
     * @param repuesto repuesto a editar
     */
    public static void showEditDialog(Models.Repuesto repuesto) {
        VBox form = buildForm(repuesto);

        FormDialog dialog = new FormDialog(
                "Editar repuesto #" + repuesto.idRepuesto(),
                form,
                () -> {
                    Map<String, Object> data = collectData(form);
                    ApiService.update(
                            ApiResource.REPUESTO,
                            repuesto.idRepuesto(),
                            data,
                            Models.Repuesto.class);
                    Notifier.info("Modo solo interfaz",
                            "Los cambios se guardaran cuando la API "
                            + "este conectada.");
                    ApiEventBus.getInstance().notifyChange();
                });
        dialog.show();
    }

    /**
     * Construye el formulario de captura de un repuesto.
     *
     * @param repuesto repuesto existente para precargar, o null si es nuevo
     * @return contenedor con los campos del formulario
     */
    private static VBox buildForm(Models.Repuesto repuesto) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(20, 24, 12, 24));

        TextField nombre = FormFields.textField(
                "Nombre", "Ej: Aceite de motor 5W30",
                repuesto != null ? repuesto.nombre() : null);

        TextField marca = FormFields.textField(
                "Marca", "Ej: Mobil",
                repuesto != null ? repuesto.marca() : null);

        TextField precio = FormFields.textField(
                "Precio unitario", "Ej: 350.00",
                repuesto != null
                        ? String.valueOf(repuesto.precioUnitario()) : null);

        TextField stock = FormFields.textField(
                "Stock", "Ej: 20",
                repuesto != null
                        ? String.valueOf(repuesto.stock()) : null);

        TextField codigo = FormFields.textField(
                "Codigo de fabricante", "Ej: MOB-5W30-4L",
                repuesto != null ? repuesto.codigoFabricante() : null);

        TextField minStock = FormFields.textField(
                "Stock minimo", "Ej: 5",
                repuesto != null
                        ? String.valueOf(repuesto.minStock()) : null);

        // Proveedor (de los proveedores registrados)
        List<Models.Proveedor> proveedores = ApiService.proveedores();
        ComboBox<Models.Proveedor> proveedorCombo =
                FormFields.comboBox(proveedores, null);
        proveedorCombo.setConverter(proveedorConverter());
        if (repuesto != null) {
            proveedores.stream()
                    .filter(p -> p.idProveedor() == repuesto.idProveedor())
                    .findFirst()
                    .ifPresent(p ->
                            proveedorCombo.getSelectionModel().select(p));
        }

        // Categoria
        List<Models.Categoria> categorias = ApiService.categorias();
        ComboBox<Models.Categoria> categoriaCombo =
                FormFields.comboBox(categorias, null);
        categoriaCombo.setConverter(categoriaConverter());
        if (repuesto != null) {
            categorias.stream()
                    .filter(c -> c.nombre().equals(repuesto.categoriaNombre()))
                    .findFirst()
                    .ifPresent(c ->
                            categoriaCombo.getSelectionModel().select(c));
        }

        form.setUserData(new Object[]{
                nombre, marca, precio, stock, codigo,
                minStock, proveedorCombo, categoriaCombo});

        FormFields.addField(form, "Nombre del repuesto:", nombre);
        FormFields.addField(form, "Marca:", marca);
        FormFields.addField(form, "Precio unitario ($):", precio);
        FormFields.addField(form, "Stock disponible:", stock);
        FormFields.addField(form, "Codigo de fabricante:", codigo);
        FormFields.addField(form, "Stock minimo (alerta):", minStock);
        FormFields.addField(form, "Proveedor:", proveedorCombo);
        FormFields.addField(form, "Categoria:", categoriaCombo);

        return form;
    }

    /**
     * Recopila los datos capturados en el formulario.
     *
     * @param form formulario del cual extraer los datos
     * @return mapa de datos listo para enviar a la API
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> collectData(VBox form) {
        Object[] f = (Object[]) form.getUserData();
        TextField nombre = (TextField) f[0];
        TextField marca = (TextField) f[1];
        TextField precio = (TextField) f[2];
        TextField stock = (TextField) f[3];
        TextField codigo = (TextField) f[4];
        TextField minStock = (TextField) f[5];
        ComboBox<Models.Proveedor> proveedorCombo =
                (ComboBox<Models.Proveedor>) f[6];
        ComboBox<Models.Categoria> categoriaCombo =
                (ComboBox<Models.Categoria>) f[7];

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre.getText());
        data.put("marca", marca.getText());
        data.put("precioUnitario", parseDouble(precio.getText()));
        data.put("stock", parseInt(stock.getText()));
        data.put("codigoFabricante", codigo.getText());
        data.put("minStock", parseInt(minStock.getText()));
        Models.Proveedor proveedor =
                proveedorCombo.getSelectionModel().getSelectedItem();
        data.put("idProveedor",
                proveedor != null ? proveedor.idProveedor() : null);
        Models.Categoria categoria =
                categoriaCombo.getSelectionModel().getSelectedItem();
        data.put("idCategoria",
                categoria != null ? categoria.idCategoria() : null);
        return data;
    }

    /**
     * Convierte texto a double de forma segura.
     *
     * @param value texto a convertir
     * @return valor numerico, o 0 si el texto no es valido
     */
    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0.0;
        }
    }

    /**
     * Convierte texto a entero de forma segura.
     *
     * @param value texto a convertir
     * @return valor entero, o 0 si el texto no es valido
     */
    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            return 0;
        }
    }

    /**
     * @return convertidor que muestra el nombre del proveedor
     */
    private static javafx.util.StringConverter<Models.Proveedor>
            proveedorConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Proveedor p) {
                return p == null ? "" : p.nombre();
            }

            @Override
            public Models.Proveedor fromString(String string) {
                return null;
            }
        };
    }

    /**
     * @return convertidor que muestra el nombre de la categoria
     */
    private static javafx.util.StringConverter<Models.Categoria>
            categoriaConverter() {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(Models.Categoria c) {
                return c == null ? "" : c.nombre();
            }

            @Override
            public Models.Categoria fromString(String string) {
                return null;
            }
        };
    }
}
