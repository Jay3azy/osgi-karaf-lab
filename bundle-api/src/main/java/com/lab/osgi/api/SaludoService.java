package com.lab.osgi.api;

/**
 * SaludoService - Contrato del servicio de saludos.
 *
 * Esta interfaz es lo ÚNICO que el bundle-cliente conoce del bundle-saludos.
 * Esto es la esencia del bajo acoplamiento en OSGi:
 *   - El proveedor implementa esta interfaz y la registra en el Service Registry.
 *   - El consumidor busca esta interfaz en el Service Registry y la invoca.
 *   - Nunca hay dependencia directa de clase a clase entre bundles.
 *
 * Patron: Service Locator / Dependency Injection via OSGi Service Registry.
 */
public interface SaludoService {

    /**
     * Genera un saludo personalizado para el nombre dado.
     *
     * @param nombre El nombre de la persona a saludar.
     * @return Un saludo completo con formato.
     */
    String saludar(String nombre);

    /**
     * Retorna el idioma en que este servicio genera saludos.
     * Permite al cliente mostrar info descriptiva del proveedor activo.
     *
     * @return Nombre del idioma (ej: "Español", "English").
     */
    String getIdioma();
}
