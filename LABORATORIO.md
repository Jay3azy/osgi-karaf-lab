# Laboratorio: OSGi y Apache Karaf
## Diseño y Arquitectura de Software

---

## 1. ¿Qué es OSGi?

**OSGi (Open Service Gateway Initiative)** es una especificación Java que define un sistema de módulos dinámicos. Permite construir aplicaciones compuestas por **bundles** (módulos JAR enriquecidos) que pueden instalarse, iniciarse, detenerse y desinstalarse **en tiempo de ejecución**, sin reiniciar la JVM.

### Capas del framework OSGi

```
┌─────────────────────────────────────────────────┐
│               SERVICE LAYER                     │
│   Registro de servicios, lookup, notificación   │
├─────────────────────────────────────────────────┤
│              LIFECYCLE LAYER                    │
│   start / stop / install / uninstall bundles    │
├─────────────────────────────────────────────────┤
│               MODULE LAYER                     │
│   Class loading, Export-Package, Import-Package │
├─────────────────────────────────────────────────┤
│              SECURITY LAYER (opt.)              │
│   Java 2 Security + constraints adicionales     │
└─────────────────────────────────────────────────┘
```

### Ciclo de vida de un bundle

```
INSTALLED → RESOLVED → STARTING → ACTIVE → STOPPING → RESOLVED → UNINSTALLED
```

---

## 2. Patrones de Arquitectura que implementa OSGi

| Patrón | Cómo lo aplica OSGi |
|--------|---------------------|
| **Microkernel / Plugin** | El framework OSGi es el kernel; los bundles son plugins instalables en caliente |
| **SOA (Service-Oriented Architecture)** | Los bundles publican y consumen servicios via Service Registry |
| **Component-Based Architecture** | Cada bundle es un componente autocontenido con dependencias declaradas |
| **Service Locator** | El BundleContext permite buscar servicios en el registry en runtime |
| **Observer / Event-Driven** | ServiceListener notifica a consumers cuando un servicio aparece o desaparece |
| **Microservicios** | Cada bundle es un servicio independiente con ciclo de vida propio |

**Patrón dominante: Microkernel + Plugin con Service Registry**

---

## 3. ¿Qué podemos hacer con OSGi + Karaf?

- ✅ **Hot deploy**: instalar o actualizar módulos sin reiniciar la aplicación
- ✅ **Ciclo de vida independiente**: detener un módulo sin afectar el sistema
- ✅ **Bajo acoplamiento**: los consumidores solo conocen interfaces, nunca implementaciones
- ✅ **Gestión de dependencias**: el framework resuelve dependencias entre bundles automáticamente
- ✅ **Extensibilidad dinámica**: agregar funcionalidades nuevas sin recompilar el sistema
- ✅ **Integración enterprise**: Apache Camel, CXF, ActiveMQ, Blueprint, etc.
- ✅ **Monitoreo y administración**: CLI de Karaf, JMX, logs unificados

---

## 4. Arquitectura del Laboratorio

```
┌─────────────────────────────────────────────────────────────────┐
│                     APACHE KARAF                                │
│                  (OSGi Container)                               │
│                                                                 │
│   ┌─────────────┐    publica     ┌─────────────────────────┐   │
│   │             │ ─────────────► │   OSGi Service Registry │   │
│   │  bundle-    │                │                         │   │
│   │  saludos    │                │  SaludoService ✓        │   │
│   │             │                └───────────┬─────────────┘   │
│   │ [PRODUCER]  │                            │ busca           │
│   └─────────────┘                            ▼                 │
│                                  ┌─────────────────────────┐   │
│   ┌─────────────┐                │                         │   │
│   │             │◄───────────────│    bundle-cliente        │   │
│   │  bundle-api │   solo conoce  │                         │   │
│   │ (interfaz)  │   la interfaz  │    [CONSUMER]           │   │
│   │             │                └─────────────────────────┘   │
│   └─────────────┘                                              │
└─────────────────────────────────────────────────────────────────┘
```

**Principio clave**: `bundle-cliente` NUNCA importa `bundle-saludos` directamente.
Solo los une la interfaz `SaludoService` del `bundle-api`.

---

## 5. Estructura del Proyecto

```
osgi-karaf-lab/
├── pom.xml                          ← Root Maven multi-módulo
├── bundle-api/                      ← Contrato compartido
│   ├── pom.xml
│   ├── bnd.bnd                      ← Metadatos OSGi (Export-Package)
│   └── src/main/java/com/lab/osgi/api/
│       └── SaludoService.java       ← Interfaz del servicio
│
├── bundle-saludos/                  ← Proveedor (Producer)
│   ├── pom.xml
│   ├── bnd.bnd
│   └── src/main/java/com/lab/osgi/saludos/
│       ├── SaludoServiceImpl.java   ← Implementación concreta
│       └── SaludoActivator.java     ← Registra el servicio al iniciar
│
└── bundle-cliente/                  ← Consumidor (Consumer)
    ├── pom.xml
    ├── bnd.bnd
    └── src/main/java/com/lab/osgi/cliente/
        └── ClienteActivator.java    ← Consume el servicio dinámicamente
```

---

## 6. Guía de Instalación y Ejecución en Apache Karaf

### Paso 1: Descargar e iniciar Apache Karaf

```bash
# Descargar Karaf 4.4.x (última versión estable)
wget https://downloads.apache.org/karaf/4.4.6/apache-karaf-4.4.6.tar.gz
tar xzf apache-karaf-4.4.6.tar.gz
cd apache-karaf-4.4.6

# Iniciar Karaf
./bin/karaf
```

### Paso 2: Compilar los bundles

```bash
# Desde la raíz del proyecto (fuera de Karaf)
mvn clean package
```

Esto genera los JARs con el MANIFEST.MF correcto en cada `target/`:
- `bundle-api/target/bundle-api-1.0.0.jar`
- `bundle-saludos/target/bundle-saludos-1.0.0.jar`
- `bundle-cliente/target/bundle-cliente-1.0.0.jar`

### Paso 3: Instalar los bundles en Karaf

```bash
# En la consola de Karaf (orden importante: API primero)

# 1. Instalar la API (contrato compartido)
karaf@root> bundle:install file:///ruta/bundle-api/target/bundle-api-1.0.0.jar
Bundle ID: 80

# 2. Instalar el proveedor del servicio
karaf@root> bundle:install file:///ruta/bundle-saludos/target/bundle-saludos-1.0.0.jar
Bundle ID: 81

# 3. Instalar el consumidor
karaf@root> bundle:install file:///ruta/bundle-cliente/target/bundle-cliente-1.0.0.jar
Bundle ID: 82

# 4. Iniciar todos
karaf@root> bundle:start 80 81 82
```

**Salida esperada:**
```
======================================
[bundle-saludos] INICIANDO...
[bundle-saludos] SaludoService registrado en el Service Registry.
[bundle-saludos] ACTIVO y listo para recibir peticiones.
======================================
======================================
[bundle-cliente] INICIANDO...
[bundle-cliente] Escuchando cambios en SaludoService...
[bundle-cliente] ACTIVO. Invocando SaludoService cada 5 segundos.
======================================
[bundle-cliente] Respuesta: [SaludoBundle] ¡Buenos días, Estudiante! Saludos desde OSGi en Español.
```

---

## 7. Comandos Karaf para el Laboratorio

```bash
# Ver todos los bundles y su estado
karaf@root> bundle:list

# Ver los servicios registrados en el registry
karaf@root> service:list com.lab.osgi.api.SaludoService

# ─── DEMOSTRACIÓN: detener bundle-saludos ──────────────────────────
karaf@root> bundle:stop 81

# Salida esperada:
# [bundle-saludos] DETENIENDOSE...
# [bundle-saludos] SaludoService retirado del Service Registry.
# [bundle-cliente] >>> SaludoService RETIRADO del registry. El cliente continuará...
# [bundle-cliente] SaludoService NO disponible. Esperando que bundle-saludos se active...

# ─── El cliente sigue vivo, solo reporta que el servicio no está disponible ───

# ─── DEMOSTRACIÓN: reiniciar bundle-saludos ─────────────────────────
karaf@root> bundle:start 81

# Salida esperada:
# [bundle-saludos] INICIANDO...
# [bundle-cliente] >>> SaludoService REGISTRADO en el registry. Retomando invocaciones...
# [bundle-cliente] Respuesta: [SaludoBundle] ¡Buenos días, OSGi! Saludos desde OSGi en Español.

# ─── El bundle-cliente retoma automáticamente sin reiniciarse ───────

# Ver headers OSGi de un bundle
karaf@root> bundle:headers 81

# Ver dependencias entre bundles
karaf@root> bundle:capabilities 80
karaf@root> bundle:requirements 81
```

---

## 8. Conceptos Clave Demostrados

### Bajo Acoplamiento
```java
// ✅ CORRECTO: cliente solo conoce la interfaz
import com.lab.osgi.api.SaludoService;   // del bundle-api

// ❌ INCORRECTO: esto rompería el bajo acoplamiento
import com.lab.osgi.saludos.SaludoServiceImpl;  // NUNCA se hace esto
```

### Service Registry Pattern
```java
// Publicar un servicio (en el proveedor)
registration = context.registerService(SaludoService.class, new SaludoServiceImpl(), props);

// Consumir un servicio (en el cliente)
ServiceReference<SaludoService> ref = context.getServiceReference(SaludoService.class);
SaludoService svc = context.getService(ref);
context.ungetService(ref); // siempre liberar la referencia
```

### Observer para Dinamismo
```java
// El cliente se suscribe a cambios del servicio
context.addServiceListener(this, "(objectClass=com.lab.osgi.api.SaludoService)");

// Es notificado automáticamente cuando el proveedor arranca o se detiene
public void serviceChanged(ServiceEvent event) {
    // ServiceEvent.REGISTERED   -> proveedor iniciado
    // ServiceEvent.UNREGISTERING -> proveedor deteniéndose
}
```

---

## 9. Comparación: Sin OSGi vs Con OSGi

| Aspecto | Sin OSGi | Con OSGi |
|---------|----------|---------|
| Actualizar un módulo | Reiniciar toda la app | `bundle:update` en caliente |
| Dependencia circular | Posible y problemática | El framework lo previene |
| Acoplamiento | Importaciones directas de clases | Solo interfaces vía Service Registry |
| Detener un componente | Imposible sin detener todo | `bundle:stop <id>` |
| Gestión de versiones | Un solo classpath global | Cada bundle tiene su propio classloader |

---

*Laboratorio completado: OSGi + Apache Karaf — Patrones Microkernel/Plugin + SOA*
