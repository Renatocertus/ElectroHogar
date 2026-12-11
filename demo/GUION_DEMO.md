# Guion de la demostración — ElectroHogar

Presentación **local**: la aplicación corre en la laptop y los datos se guardan en **MySQL en la nube (TiDB Cloud)**. Los cambios se muestran en vivo con **MySQL Workbench** usando `demo/consultas_demo.sql`.

---

## A. Antes del día (en casa)

1. **Probar desde la red del instituto (o con datos móviles).** TiDB usa el puerto **4000**; algunas redes lo bloquean. Si no conecta, compartir internet desde el celular.
2. **Comprimir la carpeta completa `ElectroHogar`.** Debe incluir `src/main/resources/application-local.properties`: ese archivo tiene la conexión a TiDB y **no está en GitHub**. Sin él, la app arranca con H2 en memoria.
3. **Si se expone en una PC del instituto (no en tu laptop):**
   - Necesita **Java 17** (JDK) y **VS Code con «Extension Pack for Java»**.
   - La primera vez, VS Code descarga las librerías de Maven (unos minutos, con internet).
   - Probarlo con anticipación. Lo más seguro es exponer desde tu laptop, donde ya está todo instalado.
4. **Guardar en Workbench la conexión a TiDB** (host, puerto `4000` y usuario: los mismos de `application-local.properties`, con SSL) y abrir `demo/consultas_demo.sql`.

## B. Arranque (5 minutos antes)

1. Abrir la carpeta `ElectroHogar` en VS Code → abrir `src/main/java/com/efe/tienda/TiendaApplication.java` → **F5** (o **Run**).
2. En la terminal debe aparecer **`[MODO ACTIVO: MYSQL 8.0]`**. Si aparece **`MODO DE RESPALDO: H2`**, no hay conexión con la nube: revisar internet antes de seguir.
3. Abrir `http://localhost:8080` en el navegador.
4. En Workbench, ejecutar el **bloque 0** (muestra la base `ElectroHogar` y sus tablas).

## C. Demostración paso a paso

| # | En la web | En Workbench (bloque de `consultas_demo.sql`) | Qué se demuestra |
|---|---|---|---|
| 1 | **Crear cuenta** con un cliente nuevo (DNI de 8 dígitos) | Bloque **1** → aparece en `usuarios` (rol CLIENTE) y en `clientes` | Registro guardado en la nube |
| 2 | **Salir** e **Iniciar sesión** con ese correo y contraseña. Mostrar que el cliente solo ve Inicio, Productos y Mis pedidos | — | Login validado contra la BD; vista de cliente |
| 3 | Buscar un producto, ver el detalle y **agregar al carrito** | Bloque **2**, consulta de `productos` (ver el stock antes) | Catálogo desde la BD |
| 4 | **Checkout** y **Confirmar compra** | Bloque **2** completo: `pedidos`, `pedido_detalles`, `comprobantes` (BOLETA B001), `productos` (stock bajó) y `movimientos_stock` (SALIDA) | Venta, IGV, stock y kardex en tiempo real |
| 5 | **Mis pedidos** → **Ver** | — | Pedidos leídos de la BD |
| 6 | **Salir** → **Administración** → **Ingresar como Administrador Demo** | — | Perspectiva del administrador |
| 7 | En **Pedidos y Ventas**, cambiar el estado a **EN CAMINO** | Bloque **3** | Actualización en la nube |
| 8 | En **Productos**, **⚡ Stock** (por ejemplo, +5) | Bloque **2**: `productos` y `movimientos_stock` (ENTRADA) | Kardex |
| 9 | **Gestión → Categorías**: enviar vacío (errores) y luego registrar una categoría con código y descripción | Bloque **4** (categorías) | Formulario **sin JavaScript** que guarda en la BD |
| 10 | **Gestión → Clientes**: registrar nombre, apellido y sexo | Bloque **4** (clientes) | Tabla con 3–4 campos sin JavaScript |
| 11 | **Comprobantes SUNAT** en el panel | Bloque **2**, consulta de `comprobantes` | **Herencia**: Boleta y Factura en la misma tabla con `tipo_comprobante` |
| 12 | Resumen del panel | Bloque **5** | Mismos totales en la web y en la BD |

## D. Si preguntan por la herencia (30 segundos)

> «`Comprobante` es una clase abstracta. `Boleta` y `Factura` heredan de ella con `extends`: reutilizan serie, número, cliente y montos, y cada una sobrescribe su serie (B001/F001) y la validación del documento (DNI de 8 dígitos o RUC de 11). JPA las guarda en una sola tabla con `@Inheritance(SINGLE_TABLE)`; la columna `tipo_comprobante` indica si la fila es BOLETA o FACTURA. Además, los repositorios heredan de `JpaRepository` y así obtienen `save`, `findAll` y `findById` sin escribir SQL.»

## E. Si preguntan cómo se conecta el formulario sin JavaScript

> «El formulario usa `th:object` y `th:field` de Thymeleaf y se envía con un POST normal de HTML. El `GestionController` lo recibe con `@ModelAttribute`, lo valida con `@Valid`, el servicio llama a `repository.save()` e Hibernate hace el `INSERT` en MySQL. Luego redirige a la misma página, que vuelve a mostrar la tabla con `th:each`.»

## F. Problemas frecuentes

| Problema | Solución |
|---|---|
| Terminal dice **H2** en vez de MySQL | Sin conexión a TiDB: cambiar a datos del celular y volver a ejecutar (F5) |
| «Port 8080 was already in use» | Hay otra ejecución abierta: detenerla (cuadrado rojo en VS Code) y volver a F5 |
| «Ya existe una cuenta con ese DNI / correo» | Usar otro DNI o correo para el cliente de la demo |
| «Para emitir una boleta se requiere un DNI válido» | El DNI debe tener exactamente 8 dígitos |
| Workbench no conecta | Revisar que la conexión tenga SSL activado y el puerto 4000 |
