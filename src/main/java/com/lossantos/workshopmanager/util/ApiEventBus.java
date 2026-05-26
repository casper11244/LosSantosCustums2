package com.lossantos.workshopmanager.util;

import com.lossantos.workshopmanager.service.LookupCaches;

import java.util.ArrayList;
import java.util.List;

/**
 * Pequeño bus de eventos para notificar cambios de configuracion de API
 * (por ejemplo: cambio de host/credenciales) para que las vistas puedan
 * refrescarse automaticamente.
 */
public final class ApiEventBus {

    private static final ApiEventBus INSTANCE = new ApiEventBus();
    private final List<Runnable> listeners = new ArrayList<>();

    private ApiEventBus() { }

    public static ApiEventBus getInstance() {
        return INSTANCE;
    }

    public void addListener(Runnable r) {
        if (r != null && !listeners.contains(r)) {
            listeners.add(r);
        }
    }

    public void removeListener(Runnable r) {
        listeners.remove(r);
    }

    public void notifyConfigChanged() {
        LookupCaches.invalidateAll();
        for (Runnable r : new ArrayList<>(listeners)) {
            try {
                r.run();
            } catch (Exception ex) {
                System.err.println("ApiEventBus listener failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Notifica cambios en los datos (creación, actualización, eliminación).
     * Este alias es útil para refrescar vistas cuando cambian datos.
     */
    public void notifyChange() {
        notifyConfigChanged();
    }
}

