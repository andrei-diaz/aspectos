# Aspectos — Demo de Spring AOP

Proyecto Spring Boot que demuestra los **5 tipos de advice** de AspectJ (`@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`) aplicados a una tienda simulada, con una interfaz web en Thymeleaf que permite visualizar en vivo cómo se disparan los aspectos al interceptar los métodos.

## Contenido

- [Requisitos](#requisitos)
- [Cómo arrancarlo](#cómo-arrancarlo)
- [Qué deberías ver](#qué-deberías-ver)
- [Los aspectos implementados](#los-aspectos-implementados)
- [Qué demuestra cada advice](#qué-demuestra-cada-advice)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Endpoints](#endpoints)

---

## Requisitos

- Java 17
- Maven 3.6+

## Cómo arrancarlo

Desde la carpeta del proyecto (`Aspectos/aspectos`):

```bash
mvn spring-boot:run
```

Espera a que aparezca en la consola `Started App in X seconds`. La aplicación queda escuchando en:

**http://localhost:8080**

Para detenerla, `Ctrl+C` en la terminal.

---

## Qué deberías ver

### 1. Al arrancar — salida en consola

Antes siquiera de abrir el navegador, la clase `App` implementa `CommandLineRunner` y ejecuta **dos pruebas automáticas** contra `TiendaService`:

- **Prueba 1:** compra exitosa de una Laptop → dispara el ciclo completo con `@AfterReturning`.
- **Prueba 2:** compra con cantidad 0 (error) → dispara `@AfterThrowing` en lugar de `@AfterReturning`.

En la consola se verá algo así:

```
--- PRUEBA 1: COMPRA EXITOSA ---
-> [@Before]: Intentando ejecutar: comprarProducto
   Argumentos: [Laptop, 1]
-> [@Around]: Iniciando cronómetro...
   [MÉTODO] Procesando compra de: Laptop
-> [@AfterReturning]: ✔ ÉXITO - Respuesta: Éxito: Se compraron 1 unidades de Laptop
-> [@After]: Limpiando recursos o cerrando logs...
-> [@Around]: Tiempo total de ejecución: 502ms

--- PRUEBA 2: COMPRA CON ERROR ---
-> [@Before]: Intentando ejecutar: comprarProducto
   Argumentos: [Smartphone, 0]
-> [@Around]: Iniciando cronómetro...
   [MÉTODO] Procesando compra de: Smartphone
-> [@AfterThrowing]: ✘ ERROR DETECTADO - Mensaje: La cantidad debe ser mayor a cero
-> [@After]: Limpiando recursos o cerrando logs...
```

Estos mismos eventos quedan registrados en `logs/tienda.log` y en memoria (para la pestaña *Aspectos en vivo*).

### 2. Pestaña **Productos** — `http://localhost:8080/productos`

Tabla con el inventario (Laptop, Smartphone, Tablet, Audífonos, Monitor) y su stock. El stock se **reduce cuando compras** desde la siguiente pestaña. Si un producto tiene menos de 3 unidades aparece en rojo.

### 3. Pestaña **Comprar** — `http://localhost:8080/comprar`

Formulario para simular compras. Cada envío del formulario invoca `TiendaService.comprarProducto(producto, cantidad)`, lo que **dispara todos los advices** del `LoggingAspect`.

Casos a probar:

| Entrada | Resultado | Advices que se disparan |
|---|---|---|
| Laptop, cantidad 1 | Mensaje verde de éxito | `@Before` → `@Around` → método → `@AfterReturning` → `@After` |
| Cualquier producto, cantidad 0 | Mensaje rojo "La cantidad debe ser mayor a cero" | `@Before` → `@Around` → método → `@AfterThrowing` → `@After` |
| Cualquier producto, cantidad 999 | Mensaje rojo "Stock insuficiente" | igual que el caso de error |

### 4. Pestaña **Aspectos en vivo** — `http://localhost:8080/aspectos` ⭐

**Esta es la página clave** para ver AOP en acción. Muestra una tabla de los últimos 100 eventos capturados por los advices, con los más recientes arriba. Cada fila tiene un badge de color según el tipo:

| Color | Advice | Significado |
|---|---|---|
| Azul | `@Before` | Se ejecutó **antes** del método |
| Amarillo | `@Around` | Envolvió al método (se registra al finalizar, con la duración) |
| Verde | `@AfterReturning` | El método terminó con **éxito** y devolvió un valor |
| Rojo | `@AfterThrowing` | El método lanzó una **excepción** |
| Gris | `@After` | Se ejecutó al final (estilo `finally`) pase lo que pase |

La página se **auto-refresca cada 3 segundos**, y tiene 4 botones de demo:

- **Disparar compra exitosa** → ejecuta `comprarProducto("Laptop", 1)`.
- **Disparar compra con error** → ejecuta `comprarProducto("Smartphone", 0)`.
- **Disparar saludo** → ejecuta `greetingService.sayHello("Visitante")` (para ver el aspecto sobre `GreetingService`).
- **Limpiar eventos** → vacía la tabla.

---

## Los aspectos implementados

El proyecto tiene **dos aspectos** en `src/main/java/com/paradigmas/aspect/`:

### `LoggingAspect`

Implementa los **5 advices** de AspectJ. Se aplica a:

- Todos los métodos de `TiendaService` (vía el pointcut `puntoDeControl()`).
- El método `GreetingService.sayHello` (solo `@Before`).

### `PerformanceAspect`

Un único `@Around` específico sobre `GreetingService.performComplexTask`, que mide el tiempo de ejecución. Ejemplo de aspecto especializado, separado del logging general.

---

## Qué demuestra cada advice

Esto es lo que estás enseñando con cada uno. Al pulsar **"Disparar compra exitosa"** en la pestaña de aspectos verás 5 filas nuevas — cada una corresponde a uno de estos:

### `@Before`

> Ejecuta código **antes** de que el método objetivo corra.

**Qué demostramos:** se puede inspeccionar el método y sus argumentos *antes* de que se ejecute, sin modificar el código del servicio. Útil para validación, auditoría de entrada, logs de "se va a ejecutar X".

En la demo: imprime el nombre del método y los argumentos recibidos.

### `@AfterReturning`

> Ejecuta código **solo si** el método terminó exitosamente, y da acceso al valor devuelto.

**Qué demostramos:** se puede capturar el resultado de un método sin modificarlo. Útil para auditoría de salida, caché de respuestas, métricas de éxito.

En la demo: captura el string devuelto por `comprarProducto` y lo loguea.

### `@AfterThrowing`

> Ejecuta código **solo si** el método lanzó una excepción, y da acceso al error.

**Qué demostramos:** se pueden centralizar el manejo de errores y las alertas de fallos sin ensuciar el código de negocio con `try/catch` repetidos. Útil para notificaciones, métricas de fallos, logging de errores.

En la demo: cuando se compra con cantidad 0, captura la `RuntimeException` y loguea el mensaje de error en rojo.

### `@After`

> Ejecuta código **siempre** al final, como un `finally`. No importa si el método terminó con éxito o con excepción.

**Qué demostramos:** se pueden liberar recursos, cerrar conexiones o dejar un registro de "método X terminó" de forma garantizada. Complementa a los dos anteriores.

En la demo: deja una línea gris al final de cada intercepción, ocurra lo que ocurra.

### `@Around`

> **Envuelve** completamente al método. Es el más potente: puede ejecutar código antes y después, modificar argumentos, modificar el resultado, o incluso **impedir** que el método se ejecute.

**Qué demostramos:** casos más avanzados como medir tiempos, implementar caché, reintentos automáticos, autorización. Tiene acceso al `ProceedingJoinPoint` y decide cuándo (y si) llamar a `proceed()`.

En la demo: inicia un cronómetro antes del método, deja correr el método con `proceed()`, y al final registra la duración total en milisegundos. Si el método lanzó excepción, también la deja registrada con la duración hasta el momento del fallo.

---

## Estructura del proyecto

```
aspectos/
├── pom.xml
├── README.md
├── logs/
│   └── tienda.log
└── src/
    └── main/
        ├── java/com/paradigmas/
        │   ├── App.java                       # punto de entrada + pruebas al arranque
        │   ├── aspect/
        │   │   ├── LoggingAspect.java         # los 5 advices
        │   │   ├── PerformanceAspect.java     # @Around especializado
        │   │   └── AspectEventRecorder.java   # bean que guarda eventos en memoria
        │   ├── controller/
        │   │   ├── GreetingController.java    # API REST (/hello, /test-time)
        │   │   └── WebController.java         # páginas Thymeleaf
        │   └── service/
        │       ├── GreetingService.java
        │       └── TiendaService.java         # servicio interceptado + inventario
        └── resources/
            ├── application.properties
            ├── static/css/style.css
            └── templates/
                ├── productos.html
                ├── comprar.html
                ├── aspectos.html
                └── fragments/layout.html
```

---

## Endpoints

### Web (Thymeleaf)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/` | redirige a `/productos` |
| GET | `/productos` | tabla del inventario |
| GET | `/comprar` | formulario de compra |
| POST | `/comprar` | procesa la compra |
| GET | `/aspectos` | eventos capturados por los aspectos |
| POST | `/aspectos/demo-exito` | dispara una compra exitosa |
| POST | `/aspectos/demo-error` | dispara una compra con error |
| POST | `/aspectos/demo-saludo` | invoca `GreetingService.sayHello` |
| POST | `/aspectos/limpiar` | vacía la lista de eventos |

### REST (original)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/hello?name=X` | devuelve `"Hola, X!"` (dispara `@Before` en `GreetingService`) |
| GET | `/test-time` | ejecuta `performComplexTask` (dispara `PerformanceAspect`) |
