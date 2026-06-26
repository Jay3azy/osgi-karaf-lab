package com.lab.osgi.cliente;

import com.lab.osgi.api.SaludoService;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceEvent;
import org.osgi.framework.ServiceListener;
import org.osgi.framework.Constants;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * ClienteActivator - BundleActivator del bundle-cliente.
 *
 * Este bundle CONSUME SaludoService del Service Registry de manera dinamica.
 *
 * Caracteristicas clave que demuestran el bajo acoplamiento OSGi:
 *
 * 1. NUNCA importa SaludoServiceImpl: solo conoce la interfaz SaludoService.
 * 2. Registra un ServiceListener: es notificado cuando SaludoService
 *    aparece (bundle-saludos starts) o desaparece (bundle-saludos stops).
 * 3. Manejo graceful de ausencia: si el servicio no esta disponible,
 *    informa sin lanzar excepciones ni detener su ejecucion.
 * 4. Usa un hilo periodico para demostrar invocaciones continuas,
 *    sobreviviendo ciclos de stop/start del bundle-saludos.
 *
 * PRUEBA EN KARAF:
 *   1. Ambos bundles activos -> cliente invoca el servicio normalmente.
 *   2. stop bundle-saludos  -> cliente muestra "servicio no disponible".
 *   3. start bundle-saludos -> cliente retoma las invocaciones automaticamente.
 */
public class ClienteActivator implements BundleActivator, ServiceListener {

    private BundleContext context;
    private ScheduledExecutorService scheduler;
    private volatile boolean activo = false;

    @Override
    public void start(BundleContext context) throws Exception {
        this.context = context;
        this.activo = true;

        System.out.println("======================================");
        System.out.println("[bundle-cliente] INICIANDO...");

        // Registramos un listener para ser notificados de cambios en SaludoService.
        // Filtro LDAP de OSGi: solo nos interesan eventos de SaludoService.
        String filtro = "(" + Constants.OBJECTCLASS + "=" + SaludoService.class.getName() + ")";
        context.addServiceListener(this, filtro);
        System.out.println("[bundle-cliente] Escuchando cambios en SaludoService...");

        // Iniciamos un scheduler que intenta invocar el servicio cada 5 segundos.
        // Esto simula un sistema en ejecucion continua.
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "cliente-scheduler");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(this::intentarSaludar, 2, 5, TimeUnit.SECONDS);

        System.out.println("[bundle-cliente] ACTIVO. Invocando SaludoService cada 5 segundos.");
        System.out.println("======================================");
    }

    @Override
    public void stop(BundleContext context) throws Exception {
        System.out.println("======================================");
        System.out.println("[bundle-cliente] DETENIENDOSE...");
        this.activo = false;

        if (scheduler != null) {
            scheduler.shutdownNow();
        }

        context.removeServiceListener(this);

        System.out.println("[bundle-cliente] DETENIDO.");
        System.out.println("======================================");
    }

    /**
     * ServiceListener: notificado cuando SaludoService cambia de estado.
     * REGISTERED = bundle-saludos arranco y registro el servicio.
     * UNREGISTERING = bundle-saludos se esta deteniendo.
     */
    @Override
    public void serviceChanged(ServiceEvent event) {
        String tipo;
        switch (event.getType()) {
            case ServiceEvent.REGISTERED:
                tipo = "REGISTRADO";
                System.out.println("\n[bundle-cliente] >>> SaludoService " + tipo
                        + " en el registry. Retomando invocaciones...\n");
                break;
            case ServiceEvent.UNREGISTERING:
                tipo = "RETIRADO";
                System.out.println("\n[bundle-cliente] >>> SaludoService " + tipo
                        + " del registry. El cliente continuara funcionando sin el.\n");
                break;
            case ServiceEvent.MODIFIED:
                tipo = "MODIFICADO";
                System.out.println("\n[bundle-cliente] >>> SaludoService " + tipo + ".\n");
                break;
            default:
                tipo = "EVENTO DESCONOCIDO";
        }
    }

    /**
     * Logica principal: obtiene el servicio del registry y lo invoca.
     * Si el servicio no esta disponible, lo indica sin lanzar excepcion.
     *
     * Patron: Service Locator dinamico con liberacion de referencia.
     * Es importante liberar la ServiceReference tras su uso para evitar
     * memory leaks y permitir al framework gestionar el ciclo de vida.
     */
    private void intentarSaludar() {
        if (!activo) return;

        ServiceReference<SaludoService> ref = null;
        try {
            // Buscamos el servicio en el registry en tiempo de ejecucion
            ref = context.getServiceReference(SaludoService.class);

            if (ref == null) {
                System.out.println("[bundle-cliente] SaludoService NO disponible. "
                        + "Esperando que bundle-saludos se active...");
                return;
            }

            SaludoService servicio = context.getService(ref);
            if (servicio == null) {
                System.out.println("[bundle-cliente] Referencia obtenida pero servicio es null.");
                return;
            }

            // Invocacion exitosa del servicio
            String[] nombres = {"Estudiante", "Arquitecto", "OSGi"};
            String nombre = nombres[(int)(System.currentTimeMillis() / 5000) % nombres.length];
            String respuesta = servicio.saludar(nombre);

            System.out.println("[bundle-cliente] Respuesta del servicio: " + respuesta);
            System.out.println("[bundle-cliente] Idioma del proveedor: " + servicio.getIdioma());

        } catch (Exception e) {
            System.out.println("[bundle-cliente] Error al invocar servicio: " + e.getMessage());
        } finally {
            // SIEMPRE liberamos la referencia al servicio
            if (ref != null) {
                context.ungetService(ref);
            }
        }
    }
}
