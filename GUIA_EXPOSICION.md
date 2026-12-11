# Guía de exposición — ElectroHogar

Esta guía reúne todo lo que necesitas para **ejecutar, entender, explicar y defender** el proyecto en la Evidencia AA4. Léela de arriba hacia abajo una vez; luego usa las secciones como consulta rápida.

**Contenido**
1. [El proyecto en 1 minuto](#1-el-proyecto-en-1-minuto)
2. [Tecnologías usadas](#2-tecnologías-usadas)
3. [Antes de exponer: abrir, ejecutar y validar](#3-antes-de-exponer-abrir-ejecutar-y-validar)
4. [Arquitectura y estructura del código](#4-arquitectura-y-estructura-del-código)
5. [Herencia (tema obligatorio)](#5-herencia-tema-obligatorio)
6. [El formulario sin JavaScript](#6-el-formulario-sin-javascript)
7. [Base de datos en la nube (TiDB Cloud)](#7-base-de-datos-en-la-nube-tidb-cloud)
8. [Login, roles y reglas de negocio](#8-login-roles-y-reglas-de-negocio)
9. [Cómo leer código (el tuyo y el de otro equipo)](#9-cómo-leer-código-el-tuyo-y-el-de-otro-equipo)
10. [Guion de la exposición](#10-guion-de-la-exposición)
11. [Lo que evalúa la rúbrica y cómo responder](#11-lo-que-evalúa-la-rúbrica-y-cómo-responder)
12. [Preguntas probables del docente (con respuesta)](#12-preguntas-probables-del-docente-con-respuesta)
13. [Problemas frecuentes](#13-problemas-frecuentes)
14. [Glosario](#14-glosario)

---

## 1. El proyecto en 1 minuto

> «**ElectroHogar** es una tienda en línea de tecnología y electrohogar. El cliente crea su cuenta, busca productos, los agrega al carrito y compra eligiendo **boleta o factura**; cada compra descuenta el stock, registra el movimiento en el kardex y emite el comprobante con el IGV desglosado. El administrador gestiona productos, pedidos, clientes, inventario y comprobantes desde un panel. Está hecho con **Spring Boot** en una arquitectura de **tres capas**, y los datos se guardan en **MySQL en la nube** con TiDB Cloud. Además, tiene páginas de gestión que registran categorías y clientes **sin usar JavaScript**, y aplica **herencia** en los comprobantes: Boleta y Factura heredan de Comprobante.»

Apréndete este párrafo: sirve para abrir la exposición y para responder «¿de qué trata su proyecto?».

---

## 2. Tecnologías usadas

| Tecnología | Versión | Para qué se usa | Dónde la ves en el código |
|---|---|---|---|
| **Java** | 17 | Lenguaje del backend (clases, herencia, polimorfismo) | Todo `src/main/java` |
| **Spring Boot** | 3.3.5 | Framework: arranca la app, configura todo y trae el servidor | `TiendaApplication.java`, `pom.xml` |
| **Tomcat embebido** | (incluido en Spring Boot) | Servidor web; atiende en `http://localhost:8080` | No se configura: viene dentro |
| **Spring MVC** | 6.1 | Controladores que responden a las URL (`@RestController`, `@Controller`) | `controller/` |
| **Thymeleaf** | 3.1 | Plantillas HTML que el servidor llena con datos (`th:each`, `th:field`) | `templates/` |
| **Spring Data JPA + Hibernate** | 3.3 / 6.5 | Acceso a datos sin escribir SQL; convierte objetos Java en filas de tablas (ORM) | `repository/`, `model/` |
| **Bean Validation** | 3.0 | Valida formularios en el servidor (`@NotBlank`, `@Email`, `@Pattern`) | `dto/CategoriaForm.java`, `dto/ClienteForm.java` |
| **MySQL / TiDB Cloud** | compatible con MySQL 8 | Base de datos **ElectroHogar** en la nube (AWS, São Paulo) | `application-local.properties` |
| **H2** | 2.2 | Base de datos en memoria de **respaldo** si no hay internet | `config/DataSourceConfig.java` |
| **HikariCP** | 5.1 | Pool de conexiones a la base de datos | `config/DataSourceConfig.java` |
| **Maven** | 3 | Descarga las librerías y compila el proyecto | `pom.xml` |
| **HTML, CSS, Bootstrap 5** | 5.3 | Diseño de las páginas | `templates/`, `static/css/` |
| **JavaScript (fetch)** | ES6 | La tienda consume la API REST sin recargar la página | `static/js/` |
| **Git + GitHub** | — | Control de versiones del código | `github.com/Renatocertus/ElectroHogar` |
| **VS Code** | — | Editor, con «Extension Pack for Java» | — |
| **MySQL Workbench** | 8 | Ver y consultar las tablas en la nube durante la demo | `demo/consultas_demo.sql` |

**Por qué estas tecnologías (si te preguntan):**
- **Spring Boot** reduce el código repetitivo frente a Servlets/JSP: trae el servidor, la configuración y la conexión a datos listas.
- **JPA** evita escribir SQL a mano: el repositorio hereda `save`, `findAll` y `findById`.
- **Thymeleaf** permite páginas que funcionan sin JavaScript, que es lo que pedía el AA4.
- **TiDB Cloud** es gratuito, compatible con MySQL y está en la nube, así que la app funciona desde cualquier PC con internet.

---

## 3. Antes de exponer: abrir, ejecutar y validar

### 3.1 Abrir el proyecto en VS Code

1. Descomprime la carpeta **`ElectroHogar`**. Comprueba que exista el archivo `src/main/resources/application-local.properties`: tiene la conexión a TiDB y **no está en GitHub**. Sin él, la app usa H2 y nada se guarda en la nube.
2. Abre VS Code → **File → Open Folder** → elige la carpeta `ElectroHogar` (la que contiene `pom.xml`).
3. La primera vez, VS Code descarga las librerías de Maven (abajo a la derecha verás «Building» o «Importing»). Espera a que termine; necesita internet.
4. Abre `src/main/java/com/efe/tienda/TiendaApplication.java`.
5. Pulsa **F5** (o el botón **Run** que aparece sobre `main`).

**Requisitos de la PC:** Java JDK 17 o superior, VS Code con «Extension Pack for Java» e internet.

### 3.2 Comprobar que se conectó a la nube

En la terminal de VS Code debe aparecer:

```
🟢 [MODO ACTIVO: MYSQL 8.0]
✅ Base de datos conectada y verificada exitosamente.
Started TiendaApplication in ... seconds
```

| Si ves… | Significa | Qué hacer |
|---|---|---|
| `MODO ACTIVO: MYSQL` | Conectado a TiDB Cloud ✅ | Todo listo |
| `MODO DE RESPALDO ACTIVO: H2` | No hay conexión con la nube | Revisa internet; usa los datos del celular; detén y pulsa F5 otra vez |
| `Port 8080 was already in use` | Ya hay otra ejecución abierta | Detén la otra (cuadrado rojo) y pulsa F5 |

**Prueba de red en el instituto** (antes de exponer), en PowerShell:

```powershell
Test-NetConnection gateway01.sa-east-1.prod.aws.tidbcloud.com -Port 4000
```

`TcpTestSucceeded : True` significa que la red deja pasar la conexión. **No cambies el puerto 8080 de la app**: 8080 es donde se ve la tienda; 4000 es el puerto de TiDB y ya está configurado.

### 3.3 Validación de 5 minutos (hazla siempre antes de exponer)

Abre `http://localhost:8080` y marca:

- [ ] El inicio muestra 6 productos con foto, precio y marca.
- [ ] **Administración → Ingresar como Administrador Demo**: el indicador superior derecho dice **«EN VIVO (MySQL en la nube)»**.
- [ ] En el panel, **Productos → ⚡ Stock** suma 1 unidad y aparece en **Movimientos Stock (Kardex)**.
- [ ] **Salir → Crear cuenta** con un DNI nuevo de 8 dígitos: entra y el menú solo muestra Inicio, Productos y Mis pedidos.
- [ ] Agrega un producto, **Continuar pedido → Confirmar compra**: aparece «¡Compra exitosa!» y el pedido en **Mis pedidos**.
- [ ] **Gestión → Categorías**: guardar vacío muestra errores en rojo; con datos, aparece en la tabla.
- [ ] En **MySQL Workbench**, `SELECT * FROM ElectroHogar.pedidos;` muestra la compra.

Si todo está marcado, el proyecto está listo.

---

## 4. Arquitectura y estructura del código

### 4.1 Tres capas (monolito)

```
Navegador (cliente / administrador)
        │  HTTP (localhost:8080)
        ▼
1. PRESENTACIÓN   templates/ (Thymeleaf) + static/ (CSS, JS)
        │  JSON (tienda)  ·  POST de formulario (gestión)
        ▼
2. APLICACIÓN     controller/  →  service/  (reglas de negocio)  ·  dto/
        │  Spring Data JPA / Hibernate
        ▼
3. DATOS          repository/  +  model/ (entidades)
        │  JDBC con SSL, puerto 4000
        ▼
   MySQL en la nube — TiDB Cloud, base ElectroHogar   (respaldo: H2 en memoria)
```

- **Monolito**: una sola aplicación contiene las tres capas, así que es fácil de ejecutar (un F5).
- **Tres capas**: cada capa tiene una responsabilidad. El controlador **no** habla directo con la base: le pide al servicio, y el servicio al repositorio.

Los diagramas del informe (`informe/diagramas/arquitectura.png` y `componentes.png`) dibujan exactamente esto.

### 4.2 Qué hay en cada carpeta

| Carpeta | Qué contiene | Ejemplo |
|---|---|---|
| `config/` | Arranque: conexión a la BD (MySQL o H2) y datos iniciales | `DataSourceConfig`, `DataInitializer` |
| `controller/` | Reciben las peticiones HTTP. **REST** devuelven JSON; **MVC** devuelven páginas | `VentaRestController`, `GestionController` |
| `service/` | Reglas de negocio: validar, calcular el IGV, descontar stock | `VentaService`, `UsuarioService` |
| `repository/` | Interfaces que hablan con la BD (heredan de `JpaRepository`) | `ProductoRepository` |
| `model/` | Entidades: cada clase es una tabla | `Producto`, `Pedido`, `Comprobante` |
| `dto/` | Objetos para recibir o enviar datos (formularios, respuestas sin contraseña) | `ClienteForm`, `SesionDTO` |
| `templates/` | HTML de Thymeleaf | `gestion/clientes.html` |
| `static/js/` | JavaScript de la tienda (catálogo, carrito, panel) | `paginas/pedidos.js` |
| `demo/` | Guion de la demo y consultas para Workbench | `GUION_DEMO.md` |

### 4.3 Recorrido de una compra (para explicar el flujo completo)

1. **Navegador** (`pedidos.js`): «Confirmar compra» envía `POST /api/ventas/procesar` con los productos, el DNI o RUC y el tipo de comprobante.
2. **Controlador** (`VentaRestController.procesarVenta`): recibe el JSON y llama al servicio.
3. **Servicio** (`VentaService.procesarVenta`):
   1. Valida las cantidades (> 0), que el producto esté activo y que haya stock.
   2. Descuenta el stock y registra la **SALIDA** en el kardex.
   3. Calcula el total y desglosa el IGV (18 %).
   4. Guarda el pedido y crea una **Boleta o Factura** (herencia).
4. **Repositorios**: `save()` en `pedidos`, `pedido_detalles`, `comprobantes`, `productos` y `movimientos_stock`.
5. **Respuesta**: el servidor devuelve el código del pedido y el navegador muestra «¡Compra exitosa!».

Todo esto ocurre dentro de una **transacción** (`@Transactional`): si algo falla (por ejemplo, falta stock), **no se guarda nada**.

---

## 5. Herencia (tema obligatorio)

### 5.1 El concepto

**Herencia**: una clase **hija** reutiliza los atributos y métodos de una clase **padre** (`extends`) y solo define lo que la hace diferente.

### 5.2 Dónde está en el proyecto

```
            Comprobante  (abstracta)          ← model/Comprobante.java
            - serie, numero, cliente, subtotal, igv, total, fecha
            + asignarNumeracion()   (común)
            + getSerieDefecto()     (abstracto)
            + documentoValido()     (abstracto)
                 ▲               ▲
        extends  │               │  extends
              Boleta          Factura        ← model/Boleta.java · model/Factura.java
              serie B001      serie F001
              exige DNI       exige RUC
              (8 dígitos)     (11 dígitos, empieza en 10 o 20)
```

```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_comprobante")
public abstract class Comprobante { ... }

@Entity
@DiscriminatorValue("BOLETA")
public class Boleta extends Comprobante {
    @Override public String getSerieDefecto() { return "B001"; }
    @Override public boolean documentoValido(String doc) { return doc.matches("\\d{8}"); }
}
```

### 5.3 Cómo explicarla (30 segundos)

> «Una boleta y una factura comparten casi todo: serie, número, cliente, montos y fecha. Por eso creamos la clase abstracta **Comprobante** con lo común, y **Boleta** y **Factura** heredan de ella con `extends`. Cada hija **sobrescribe** (`@Override`) lo que la diferencia: su serie y cómo valida el documento: DNI de 8 dígitos o RUC de 11. Es abstracta porque no existe un "comprobante genérico".»

### 5.4 Conceptos que te pueden preguntar

| Concepto | En el proyecto |
|---|---|
| **Clase abstracta** | `Comprobante` no se puede instanciar (`new Comprobante()` no compila) |
| **Método abstracto** | `getSerieDefecto()` y `documentoValido()`: se declaran en el padre y se implementan en las hijas |
| **Sobrescritura (`@Override`)** | Cada hija redefine esos métodos |
| **Polimorfismo** | En `VentaService`, la variable es de tipo `Comprobante`, pero contiene una `Boleta` o una `Factura`. El mismo código (`comprobante.documentoValido(...)`) se comporta distinto según el objeto |
| **Herencia en la base de datos** | `SINGLE_TABLE`: boletas y facturas en **una sola tabla** (`comprobantes`); la columna `tipo_comprobante` (discriminador) dice cuál es cuál |
| **Herencia de interfaces** | Los 10 repositorios hacen `extends JpaRepository<Entidad, Long>` y heredan `save`, `findAll`, `findById`, `count` y `delete` sin escribirlos |

**Para mostrarlo en vivo:**
1. Compra con **Factura** (RUC `20512345678`).
2. Abre **Comprobantes SUNAT** en el panel.
3. En Workbench, ejecuta `SELECT tipo_comprobante, serie, numero FROM ElectroHogar.comprobantes;`: verás BOLETA y FACTURA en la misma tabla.

---

## 6. El formulario sin JavaScript

### 6.1 La restricción

El AA4 pedía: un formulario HTML que **guarde en la base de datos**, una **tabla** con 3 o 4 campos (nombre, apellido, sexo) y un formulario de **categoría con código y descripción**, **sin JavaScript** y **sin Postman ni Thunder Client**.

### 6.2 La alternativa: renderizado en el servidor con Thymeleaf + Spring MVC

En lugar de JavaScript (`fetch` + JSON), usamos lo que el navegador **ya sabe hacer solo**: **enviar un formulario HTML con `method="post"`**. El servidor recibe los datos, los guarda y devuelve la página ya armada.

- `http://localhost:8080/gestion/categorias`: código, nombre y descripción.
- `http://localhost:8080/gestion/clientes`: nombre, apellido, sexo, documento y correo.

**Por qué funciona sin JavaScript:** el envío de formularios es una función nativa del HTML (existe desde mucho antes que JavaScript). El navegador arma la petición `POST` con los campos del formulario, y Thymeleaf genera en el servidor el HTML de la tabla. El navegador solo muestra lo que recibe. Puedes comprobarlo: esas páginas **no tienen ni una etiqueta `<script>`**.

### 6.3 Paso a paso («el medio que los conecta»)

```
1. GET /gestion/clientes      → GestionController.clientes()  → Thymeleaf pinta formulario + tabla
2. Usuario llena y pulsa «Registrar cliente»
3. POST /gestion/clientes     (el navegador envía nombres=Rosa&apellidos=Quispe&sexo=F…)
4. GestionController.registrarCliente(@Valid @ModelAttribute ClienteForm form, BindingResult errores)
       ├─ ¿hay errores? → vuelve a mostrar la página con los mensajes en rojo (th:errors)
       └─ todo bien     → clienteService.registrar(form) → clienteRepository.save(cliente) → INSERT en MySQL
5. return "redirect:/gestion/clientes"   (patrón Post / Redirect / Get)
6. El navegador vuelve a pedir la página → th:each pinta la tabla con el cliente nuevo
```

**Las piezas clave:**

| Pieza | Qué hace | Dónde |
|---|---|---|
| `th:action="@{/gestion/clientes}"` + `method="post"` | A dónde se envía el formulario | `templates/gestion/clientes.html` |
| `th:object="${clienteForm}"` | Une el formulario con un objeto Java | mismo archivo |
| `th:field="*{nombres}"` | Une cada `input` con un atributo del objeto | mismo archivo |
| `@ModelAttribute ClienteForm form` | Spring convierte los datos del POST en el objeto | `GestionController.java` |
| `@Valid` + `BindingResult` | Valida (`@NotBlank`, `@Email`, `@Pattern`) y guarda los errores | `GestionController.java`, `dto/ClienteForm.java` |
| `repository.save()` | Hibernate genera el `INSERT` | `service/ClienteService.java` |
| `th:each="c : ${clientes}"` | Repite una fila de la tabla por cada cliente | `templates/gestion/clientes.html` |
| `th:errors="*{nombres}"` | Muestra el mensaje de error junto al campo | mismo archivo |

### 6.4 Diferencia con el resto de la tienda

| | Tienda (catálogo, carrito, panel) | Gestión (categorías, clientes) |
|---|---|---|
| Cómo envía | JavaScript `fetch()` → JSON | Formulario HTML `POST` |
| Quién arma el HTML | El navegador (JS) | El servidor (Thymeleaf) |
| Controlador | `@RestController` (devuelve JSON) | `@Controller` (devuelve una página) |
| ¿Usa JavaScript? | Sí | **No** |

> Frase para la exposición: «La restricción aplicaba al formulario, así que lo resolvimos con renderizado del lado del servidor: el formulario HTML se envía solo, Spring MVC recibe los datos con `@ModelAttribute`, los valida con `@Valid`, los guarda con JPA y Thymeleaf devuelve la página con la tabla actualizada.»

---

## 7. Base de datos en la nube (TiDB Cloud)

- **Qué es:** TiDB Cloud es un servicio de base de datos en la nube, **compatible con MySQL** (se usa el mismo driver, el mismo SQL y MySQL Workbench). Plan gratuito, en AWS São Paulo.
- **Base:** `ElectroHogar`, con 10 tablas: `productos`, `categorias`, `marcas`, `movimientos_stock`, `clientes`, `pedidos`, `pedido_detalles`, `comprobantes`, `usuarios` y `roles`.
- **Conexión:** puerto **4000** con **SSL** (cifrado). Las credenciales están en `application-local.properties`, que **no se sube a GitHub** (está en `.gitignore`).
- **Creación de tablas:** Hibernate las crea o actualiza al arrancar (`ddl-auto=update`), y `DataInitializer` carga los datos iniciales solo si están vacías.
- **Respaldo:** si no hay conexión, `DataSourceConfig` arranca con **H2 en memoria** (la app no se cae, pero los datos se pierden al cerrarla).
- **En la demo:** cada acción en la web se comprueba en Workbench con `demo/consultas_demo.sql`.

---

## 8. Login, roles y reglas de negocio

**Login y roles**
- **Crear cuenta** → `POST /api/usuarios/registro-cliente`: crea el **Usuario** (rol CLIENTE) y su ficha de **Cliente** con el DNI. Se rechaza un correo o un DNI repetido.
- **Iniciar sesión** → `POST /api/usuarios/login`: valida correo y contraseña en la tabla `usuarios` y devuelve los datos **sin la contraseña** (`SesionDTO`).
- El **cliente** solo ve Inicio, Productos y Mis pedidos. **Administración** y **Gestión** se muestran al visitante (acceso de demostración) y al administrador.
- **Administrador Demo:** un clic que inicia sesión con la cuenta `admin@efe.com` de la base.

**Reglas de negocio principales**

| Regla | Dónde |
|---|---|
| Sin stock → «Agotado» y no se puede comprar | `tarjeta-producto.js`, `VentaService` |
| No se compra más de lo que hay en stock | `carrito.js` y `VentaService` (doble validación) |
| Cantidad > 0 y envío nunca negativo | `VentaService` |
| Precios con IGV 18 % incluido; el comprobante desglosa base + IGV = total | `VentaService` |
| Boleta: DNI de 8 dígitos, serie B001 · Factura: RUC de 11 dígitos, serie F001 | `Boleta`, `Factura` |
| Toda venta o ajuste deja un registro en el kardex | `VentaService`, `ProductoService` |
| Productos eliminados se desactivan y no se venden | `ProductoService`, `VentaService` |
| Correo, DNI y código de categoría no se repiten | `UsuarioService`, `GestionController` |

---

## 9. Cómo leer código (el tuyo y el de otro equipo)

La rúbrica evalúa **leer en pantalla el código de otro equipo e interpretarlo**. Casi todos los proyectos Spring Boot siguen el mismo patrón, así que usa esta receta.

### 9.1 Receta en 5 pasos

1. **Busca las URL:** abre `controller/` y lee las anotaciones `@GetMapping("/...")` y `@PostMapping("/...")`. Te dicen qué pantallas o servicios existen.
2. **Sigue la llamada:** dentro del método del controlador verás algo como `xxxService.hacerAlgo(...)`. Ábrelo (Ctrl + clic en VS Code).
3. **Lee la regla de negocio** en el servicio: validaciones (`if ... throw`), cálculos y el `save()`.
4. **Mira la entidad** (`@Entity`) para saber qué tabla y qué columnas se guardan.
5. **Mira la vista**: la plantilla HTML (`th:each`, `th:field`) o el JS (`fetch`) que llama a esa URL.

### 9.2 Plantilla para explicarlo en voz alta

> «Este es el controlador **X**. Cuando el usuario entra a **/ruta**, el método **Y** recibe la petición, llama al servicio **Z**, que valida **…** y guarda en la tabla **…** mediante el repositorio. Luego devuelve **una página / un JSON** que muestra **…**.»

### 9.3 Anotaciones que verás en cualquier proyecto Spring

| Anotación | Qué significa |
|---|---|
| `@SpringBootApplication` | Clase principal: arranca la aplicación |
| `@RestController` | Controlador que devuelve **datos (JSON)** |
| `@Controller` | Controlador que devuelve una **página HTML** |
| `@RequestMapping("/api/x")` | Prefijo de las URL del controlador |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | Consultar / crear / actualizar / eliminar |
| `@PathVariable` | Valor que viene en la URL (`/productos/{id}`) |
| `@RequestBody` | Objeto que viene en el cuerpo JSON |
| `@ModelAttribute` | Objeto que viene de un formulario HTML |
| `@Valid` | Aplica las validaciones del objeto |
| `@Service` | Clase con la lógica de negocio |
| `@Transactional` | Todo el método se guarda junto o no se guarda nada |
| `@Repository` / `extends JpaRepository` | Acceso a la base de datos |
| `@Entity` / `@Table` | La clase es una tabla |
| `@Id` / `@GeneratedValue` | Clave primaria autoincremental |
| `@ManyToOne` / `@OneToMany` / `@OneToOne` | Relaciones entre tablas |
| `@Inheritance` / `@DiscriminatorValue` | Herencia de entidades |
| `@Autowired` o constructor | Inyección de dependencias: Spring entrega el objeto listo |

### 9.4 Thymeleaf en 30 segundos

| Atributo | Qué hace |
|---|---|
| `th:text="${x}"` | Escribe un valor |
| `th:each="c : ${lista}"` | Repite el elemento por cada ítem |
| `th:if="${cond}"` | Muestra solo si se cumple |
| `th:object` / `th:field` | Enlazan el formulario con un objeto Java |
| `th:action="@{/ruta}"` | URL a la que se envía el formulario |
| `th:errors` | Muestra los errores de validación |

### 9.5 Practica antes del día

Abre `controller/VentaRestController.java` y aplica la receta hasta llegar a `VentaService.procesarVenta`. Luego haz lo mismo con `GestionController.registrarCliente`. Si puedes explicar esos dos recorridos sin leer esta guía, estás listo para leer el código de cualquier equipo.

---

## 10. Guion de la exposición

Duración sugerida: **6–8 minutos**. Habla en tono formal y breve.

| Minuto | Qué decir o mostrar |
|---|---|
| 0:00 | Presentación y el párrafo de la sección 1 |
| 0:45 | Tecnologías (sección 2) y por qué Spring Boot + TiDB |
| 1:30 | Diagrama de arquitectura: tres capas y la base en la nube |
| 2:30 | **Demo cliente:** crear cuenta, buscar, carrito, comprar con **factura**, Mis pedidos |
| 4:00 | **Workbench:** mostrar el pedido, el comprobante y el stock que bajó |
| 4:45 | **Herencia:** diagrama UML + `Comprobante`/`Boleta`/`Factura` + BOLETA y FACTURA en la misma tabla |
| 5:45 | **Formulario sin JavaScript:** Gestión → enviar vacío (errores) → registrar → Workbench |
| 6:45 | **Admin:** cambiar el estado de un pedido y ajustar stock (kardex) |
| 7:30 | Cierre: qué se cumplió y qué mejoraríamos (contraseñas con BCrypt, entrega continua) |

Orden detallado y consultas de cada paso: [`demo/GUION_DEMO.md`](demo/GUION_DEMO.md).

---

## 11. Lo que evalúa la rúbrica y cómo responder

| Criterio (4 pts c/u) | Qué hacer para el máximo |
|---|---|
| **Uso de la sintaxis** | Explicar con seguridad cualquier componente, incluso uno que no escribiste tú. La app compila y funciona sin errores |
| **Interpretación del código** | Leer **con fluidez** el código de otro equipo usando la receta de la sección 9 |
| **Entrega continua (CD)** | Hoy la entrega es **manual** (repositorio en GitHub + ejecución local). Si preguntan, explica cómo se automatizaría: un flujo de **GitHub Actions** que compile, ejecute pruebas y genere el `.jar` en cada `push` |
| **Conexión entre componentes** | Mostrar que la tienda y el panel consumen la **API REST** (JSON), que la app se conecta a un **servicio externo** (TiDB Cloud) y que Workbench usa la misma base |
| **Estructura y sustentación** | Informe ordenado (ya lo está). Exponer claro y breve. **Hacer una pregunta a otro equipo con contexto laboral** |

**Preguntas para otros equipos (contexto laboral):**
- «Si su sistema recibiera 1 000 pedidos al día, ¿cómo evitarían vender un producto que ya no tiene stock cuando dos clientes compran al mismo tiempo?»
- «Si su aplicación pasara a producción en una empresa, ¿cómo protegerían las contraseñas de los usuarios y quién tendría acceso a la base de datos?»
- «¿Cómo harían para que una actualización del sistema llegue a los usuarios sin detener la tienda?»

---

## 12. Preguntas probables del docente (con respuesta)

| Pregunta | Respuesta sugerida |
|---|---|
| ¿Dónde aplicaron herencia? | En los comprobantes: `Comprobante` es abstracta y `Boleta` y `Factura` la extienden; cada una sobrescribe su serie y la validación del documento. También en los repositorios, que heredan de `JpaRepository` |
| ¿Qué es polimorfismo en su código? | `VentaService` trabaja con una variable `Comprobante` sin saber si es boleta o factura; al llamar `documentoValido()` se ejecuta la versión de la clase real |
| ¿Cómo guardan boleta y factura? | En una sola tabla (`SINGLE_TABLE`), con la columna `tipo_comprobante` como discriminador |
| ¿Cómo guardan sin JavaScript? | Con un formulario HTML `POST` procesado por un `@Controller` de Spring MVC con `@ModelAttribute` y `@Valid`; Thymeleaf devuelve la página con la tabla |
| ¿Qué diferencia hay entre `@Controller` y `@RestController`? | `@Controller` devuelve una vista HTML; `@RestController` devuelve datos en JSON |
| ¿Qué es un DTO? | Un objeto para transportar datos entre capas. Por ejemplo, `SesionDTO` devuelve el usuario **sin** la contraseña |
| ¿Por qué TiDB y no MySQL local? | Para que la base esté en la nube: la app funciona desde cualquier PC con internet y es compatible con MySQL |
| ¿Qué pasa si no hay internet? | La app arranca con H2 en memoria (respaldo) y lo indica en el panel; los datos de esa sesión no se guardan en la nube |
| ¿Qué pasa si compro más de lo que hay? | Se valida en el navegador y otra vez en el servidor; la venta se rechaza y no se guarda nada (`@Transactional`) |
| ¿Cómo calculan el IGV? | Los precios incluyen IGV: base = total / 1.18 e IGV = total − base, así base + IGV = total |
| ¿Las contraseñas están seguras? | Es una demostración académica: se guardan en texto plano. En producción usaríamos **BCrypt** con **Spring Security** |
| ¿Por qué el admin entra con un clic? | Es un acceso de demostración que inicia sesión con la cuenta admin de la base; el cliente no ve el panel |
| ¿Cómo se despliega? | Código en GitHub; se ejecuta localmente con F5 y se conecta a la base en la nube. Se podría automatizar con GitHub Actions |
| ¿Por qué tres capas? | Separar responsabilidades: la vista no conoce la base de datos y las reglas de negocio están en un solo lugar; así es más fácil mantener y probar |

---

## 13. Problemas frecuentes

| Problema | Solución |
|---|---|
| Terminal dice **H2** | Sin conexión a TiDB: internet o datos del celular, y F5 de nuevo |
| «Port 8080 was already in use» | Hay otra ejecución abierta: detenerla y F5 |
| VS Code no muestra «Run» | Espera a que termine de cargar Java/Maven (barra inferior) o recarga la ventana (Ctrl + Shift + P → «Reload Window») |
| «Ya existe una cuenta con ese DNI» | Usa otro DNI o inicia sesión con esa cuenta |
| «Para emitir una factura se requiere un RUC válido» | RUC de 11 dígitos que empiece con 10 o 20 |
| El ajuste de stock no hace nada | Reinicia la app (detener + F5) para usar la última versión del código |
| Workbench no conecta | Puerto 4000 y SSL activado en la conexión |

---

## 14. Glosario

| Término | Significado |
|---|---|
| **API REST** | Conjunto de URL que devuelven o reciben datos en JSON |
| **JSON** | Formato de texto para intercambiar datos (`{"nombre":"Rosa"}`) |
| **ORM** | Técnica que convierte objetos Java en filas de tablas (Hibernate) |
| **JPA** | Estándar de Java para el ORM |
| **Entidad** | Clase Java que representa una tabla (`@Entity`) |
| **Repositorio** | Interfaz que guarda y busca entidades |
| **DTO** | Objeto para transportar datos entre capas |
| **Transacción** | Grupo de operaciones que se guardan todas o ninguna |
| **Kardex** | Historial de entradas y salidas del inventario |
| **Discriminador** | Columna que indica a qué subclase pertenece una fila |
| **Post/Redirect/Get** | Tras guardar un formulario se redirige a la página, para no duplicar el envío al recargar |
| **Renderizado en el servidor** | El servidor arma el HTML completo antes de enviarlo (Thymeleaf) |
| **SSL** | Cifrado de la conexión entre la app y la base de datos |
| **CI/CD** | Integración y entrega continua: compilar, probar y publicar automáticamente en cada cambio |
