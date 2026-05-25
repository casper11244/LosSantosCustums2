package com.lossantos.receptionist.service;

import com.lossantos.receptionist.model.Models;
import com.lossantos.receptionist.view.components.FacturaPrintDialog;
import com.lossantos.receptionist.view.components.Notifier;

import java.util.Optional;

/**
 * Orquesta la carga del detalle de factura desde la API y abre la vista de impresion.
 */
public final class FacturaPrintService {

    private FacturaPrintService() { }

    public static void imprimir(Models.Facturacion factura) {
        try {
            int idCliente = resolverIdCliente(factura);
            if (idCliente <= 0) {
                Notifier.error("No se encontro el ID del cliente para esta factura.");
                return;
            }

            Optional<Models.DetalleFacturaCompleta> detalle =
                    ApiService.detalleFacturaParaImprimir(idCliente, factura.idFacturacion());
            if (detalle.isEmpty()) {
                Notifier.error("No se encontro el detalle de la factura #"
                        + factura.idFacturacion() + " para el cliente #" + idCliente);
                return;
            }

            FacturaPrintDialog.show(detalle.get());
        } catch (RuntimeException ex) {
            Notifier.error("No se pudo imprimir la factura: " + ex.getMessage());
        }
    }

    private static int resolverIdCliente(Models.Facturacion factura) {
        if (factura.idCliente() != null && factura.idCliente() > 0) {
            return factura.idCliente();
        }
        return ApiService.idClientePorFacturacion(factura.idFacturacion());
    }
}
