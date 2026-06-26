package com.lab.osgi.saludos;

import com.lab.osgi.api.SaludoService;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

import java.util.Hashtable;

/**
 * SaludoActivator - BundleActivator del bundle-saludos.
 *
 * El BundleActivator es el punto de entrada del ciclo de vida OSGi.
 * El framework llama a:
 *   - start() cuando el bundle pasa a estado ACTIVE
 *   - stop()  cuando el bundle es detenido (stop bundle-saludos en Karaf)
 *
 * Al iniciar: registramos SaludoServiceImpl en el Service Registry.
 * Al detener: retiramos el servicio. El bundle-cliente detecta esto
 *             automaticamente y gestiona la ausencia del servicio
 *             sin lanzar excepciones ni caerse.
 *
 * Esto demuestra el principio fundamental de OSGi:
 * los servicios son dinamicos - pueden aparecer y desaparecer en runtime.
 */
public class SaludoActivator implements BundleActivator {

    private ServiceRegistration<SaludoService> registration;

    @Override
    public void start(BundleContext context) throws Exception {
        System.out.println("======================================");
        System.out.println("[bundle-saludos] INICIANDO...");

        // Creamos la implementacion del servicio
        SaludoServiceImpl servicio = new SaludoServiceImpl();

        // Propiedades opcionales del servicio (visibles en el Service Registry)
        Hashtable<String, Object> props = new Hashtable<>();
        props.put("idioma", servicio.getIdioma());
        props.put("bundle.proveedor", "com.lab.osgi.saludos");
        props.put("version", "1.0.0");

        // Registramos el servicio bajo la interfaz SaludoService
        // El bundle-cliente buscara exactamente por esta interfaz
        registration = context.registerService(
                SaludoService.class,
                servicio,
                props
        );

        System.out.println("[bundle-saludos] SaludoService registrado en el Service Registry.");
        System.out.println("[bundle-saludos] Idioma: " + servicio.getIdioma());
        System.out.println("[bundle-saludos] ACTIVO y listo para recibir peticiones.");
        System.out.println("======================================");
    }

    @Override
    public void stop(BundleContext context) throws Exception {
        System.out.println("======================================");
        System.out.println("[bundle-saludos] DETENIENDOSE...");

        if (registration != null) {
            // Al hacer unregister, el Service Registry notifica a todos
            // los consumidores que este servicio ya no esta disponible.
            registration.unregister();
            registration = null;
            System.out.println("[bundle-saludos] SaludoService retirado del Service Registry.");
        }

        System.out.println("[bundle-saludos] DETENIDO. El sistema sigue funcionando.");
        System.out.println("======================================");
    }
}
