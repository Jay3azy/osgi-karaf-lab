package com.lab.osgi.saludos;

import com.lab.osgi.api.SaludoService;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

import java.time.LocalTime;
import java.util.Hashtable;

/**
 * SaludoServiceImpl - Implementacion concreta de SaludoService.
 *
 * Se registra en el OSGi Service Registry al activar el bundle
 * y se da de baja al detenerlo. El bundle-cliente nunca importa
 * esta clase directamente; solo conoce la interfaz SaludoService.
 *
 * Patron OSGi: Whiteboard / Service Registry
 */
public class SaludoServiceImpl implements SaludoService {

    private final String idioma = "Español";

    @Override
    public String saludar(String nombre) {
        String momento = obtenerMomento();
        return String.format("[SaludoBundle] ¡Buenos %s, %s! Saludos desde el bundle OSGi en %s.",
                momento, nombre, idioma);
    }

    @Override
    public String getIdioma() {
        return idioma;
    }

    /**
     * Devuelve el momento del dia segun la hora actual.
     */
    private String obtenerMomento() {
        int hora = LocalTime.now().getHour();
        if (hora >= 6 && hora < 12)  return "días";
        if (hora >= 12 && hora < 18) return "tardes";
        return "noches";
    }
}
