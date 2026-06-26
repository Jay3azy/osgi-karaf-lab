# OSGi Karaf Lab - Arquitectura de Software

Laboratorio de patrones de arquitectura con OSGi y Apache Karaf.

## ¿Qué es OSGi?

OSGi (Open Service Gateway Initiative) es una especificación Java que define un sistema de módulos dinámicos. Permite construir aplicaciones compuestas por **bundles** que pueden instalarse, iniciarse, detenerse y desinstalarse en tiempo de ejecución, sin reiniciar la JVM.

## Patrones de Arquitectura

| Patrón | Descripción |
|--------|-------------|
| **Microkernel + Plugin** | Karaf es el kernel, los bundles son plugins intercambiables |
| **SOA** | Los bundles publican y consumen servicios via Service Registry |
| **Component-Based** | Cada bundle es autocontenido con dependencias declaradas |
| **Observer** | ServiceListener notifica cambios cuando un servicio aparece o desaparece |

## Estructura del Proyecto

\\\
osgi-karaf-lab/
├── bundle-api/        ← Interfaz compartida (SaludoService)
├── bundle-saludos/    ← Proveedor del servicio
└── bundle-cliente/    ← Consumidor dinámico del servicio
\\\

## Arquitectura

\\\
┌─────────────────────────────────────────┐
│           APACHE KARAF                  │
│                                         │
│  bundle-saludos ──► Service Registry    │
│                          │              │
│                          ▼              │
│  bundle-api          bundle-cliente     │
│  (interfaz)     ◄────────────────────  │
└─────────────────────────────────────────┘
\\\

## Requisitos

- Java 17
- Apache Maven 3.9+
- Apache Karaf 4.4.11

## Instalación

### 1. Compilar
\\\ash
mvn clean package
\\\

### 2. Iniciar Karaf
\\\ash
# Windows
.\bin\karaf.bat
\\\

### 3. Instalar bundles en Karaf
\\\ash
bundle:install file:///C:/lab/bundle-api-1.0.0.jar
bundle:install file:///C:/lab/bundle-saludos-1.0.0.jar
bundle:install file:///C:/lab/bundle-cliente-1.0.0.jar

bundle:start 53 54 55
\\\

## Demostración de Bajo Acoplamiento

\\\ash
# Detener el proveedor - el cliente sigue vivo
bundle:stop 54

# Reiniciar el proveedor - el cliente retoma automáticamente
bundle:start 54
\\\

## Resultado Esperado

\\\
[bundle-saludos] DETENIDO. El sistema sigue funcionando.
[bundle-cliente] SaludoService NO disponible. Esperando que bundle-saludos se active...
[bundle-cliente] >>> SaludoService REGISTRADO en el registry. Retomando invocaciones...
[bundle-cliente] Respuesta: ¡Buenos tardes, Arquitecto! Saludos desde el bundle OSGi en Español.
\\\

## Tecnologías

- **Java 17**
- **OSGi R7**
- **Apache Karaf 4.4.11**
- **Apache Felix** (implementación OSGi)
- **Maven + BND Plugin**
