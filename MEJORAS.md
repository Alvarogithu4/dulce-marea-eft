# Mejoras aplicadas — Dulce Marea

Revisión hecha contra la ficha del caso (C1 a C8 + regla R2) y comparada con el proyecto de referencia TecnoFix.
Cada cambio indica **qué** se hizo, **dónde** y **por qué**, para poder explicarlo en la defensa.

## 1. Correcciones (errores reales encontrados al probar)

| # | Problema | Archivo(s) | Solución |
|---|---|---|---|
| 1 | Si el script SQL se ejecutaba desde una consola en *latin1*, palabras como "Temático" o "Pequeña" quedaban mal guardadas y **la app se caía al cargar los pedidos**. | `scripts/dulce_marea_mysql.sql`, `conexion/ConexionBD.java` | Se agregó `SET NAMES utf8mb4;` al inicio del script y `characterEncoding=UTF-8` a la URL de conexión. |
| 2 | En el formulario, el mensaje de error aparecía al final del área con scroll: **el usuario no lo veía** al presionar "Guardar". | `view/pedido-form-view.fxml` | El `lblErrorFormulario` se movió fuera del `ScrollPane`, justo encima de los botones. |
| 3 | La barra superior mostraba textos cortados ("Bus…", "Ti…", "Registrar ped…"). | `view/main-view.fxml`, `App.java` | `minWidth="-Infinity"` (usar ancho preferido) en etiquetas y botones; ancho mínimo de ventana 1100. |
| 4 | La fila seleccionada no se leía (texto blanco sobre el color del estado). | `view/estilos.css` | Regla `:selected` más específica para que siempre se vea rosada con texto blanco. |
| 5 | Etiquetas cortadas en el formulario ("Fecha entrega (dd/mm/…"). | `view/pedido-form-view.fxml` | Columna de etiquetas de 175 a 215 px. |
| 6 | El detalle del cliente se cortaba con "…". | `view/main-view.fxml` | `minHeight="-Infinity"` para que el texto haga salto de línea. |

## 2. Mejoras de cumplimiento de la ficha

| Condición | Antes | Ahora |
|---|---|---|
| **C6 – estados en orden** | Al editar se podía saltar de "Recibido" a "Entregado" o retroceder. | Solo se puede **mantener o avanzar al siguiente estado**. Se valida en 3 capas: el `ComboBox` solo ofrece el estado actual y el siguiente; `Pedido.puedeCambiarAEstado(...)` define la regla; `PedidoRepository.validarModificacion(...)` la hace cumplir con un mensaje claro. (TecnoFix hace lo mismo.) |
| **C2 – precio** | Los precios ($18.000, $9.000, $1.800…) estaban **repetidos** en `FormularioController` para la vista previa. Si se cambiaba un precio en el modelo, el formulario mostraba otro. | Cada subclase tiene `calcularPrecio(...)` estático con su regla, y `calcularPrecioTotal()` lo usa. El formulario llama a ese mismo método → **una sola fuente de verdad, MVC respetado**. |
| **Sobrecarga con descuento** | Mostraba precio final y base. | Además muestra el **ahorro** (igual que TecnoFix). |

## 2b. Mejoras opcionales para la demo

| Mejora | Archivos | Cómo funciona |
|---|---|---|
| **DatePicker para la fecha de entrega** | `view/pedido-form-view.fxml`, `controller/FormularioController.java` | El `TextField` de fecha se reemplazó por un `DatePicker` no editable (la fecha se elige en el calendario → imposible escribir un formato malo). Un `StringConverter` lo muestra como `dd/MM/yyyy`, igual que pide el caso. Si no se elige fecha aparece "Selecciona la fecha de entrega en el calendario.". La regla "posterior a la fecha de registro" la sigue validando el modelo (`Pedido.setFechas`). |
| **Botón "Avanzar estado"** | `view/main-view.fxml`, `MainController.onAvanzarEstado()`, `PedidoRepository.avanzarEstado()`, `PedidoDAO/PedidoDAOImpl.actualizarEstado()` | Con un clic pasa el pedido seleccionado al estado siguiente (C6), previa confirmación "Recibido → En preparación". Respeta MVC: Controlador → Repository (regla: un pedido Entregado no avanza) → DAO (`UPDATE pedido SET id_estado = ? WHERE id_pedido = ?` con `PreparedStatement` y verificación de filas afectadas). El botón se desactiva si no hay selección o si el pedido ya está Entregado. |

## 3. Simplificaciones y limpieza

- `Pedido.nombreEstadoDe(...)` e `idEstadoDe(...)`: se reemplazaron los `switch ->` por la lista `NOMBRES_ESTADOS` (posición = número − 1). Menos código y un solo lugar con los nombres.
- `Torta.calcularPrecio(...)`: `if / else if` en vez de `switch ->`, más fácil de leer y explicar.
- `FormularioController.onGuardar()`: se eliminó una llamada a `obtenerDetalleDecoracion()` cuyo resultado no se usaba.
- `MainController`: `new Locale("es","CL")` (obsoleto desde Java 19) → `Locale.of("es","CL")`.
- `ReglaNegocioException`: se agregó `serialVersionUID` (quita la advertencia del compilador).

## 4. IntelliJ IDEA

- Carpeta `.idea/` con JDK 21, codificación UTF-8 y **dos configuraciones de ejecución listas**: `DulceMarea (Maven javafx:run)` y `DulceMarea (Launcher)`.
- `.gitignore` ya no excluye `.idea/` (solo el `workspace.xml` personal), así ambos integrantes comparten la misma configuración.
- README actualizado con los pasos para abrir el proyecto y una tabla de cumplimiento C1–C8 + R2.

## 5. Cómo se verificó

- Compilación completa sin errores, tanto modular (con `module-info.java`) como no modular.
- 40 pruebas automáticas contra la base de datos real cargada con el script: precios de los 3 tipos, descuento, todas las validaciones de C5/C7, RUT, `Decorable`, R2 (el 5.º pedido se rechaza), código duplicado, orden de estados, registro de cliente nuevo, editar y eliminar. También se prueba "Avanzar estado" (1 → 2 y que un Entregado no avance). **40/40 correctas.**
- La interfaz se abrió y se probó: cargar, seleccionar, cotizar con descuento, editar (lista de estados), registrar con datos malos (mensaje visible) y registrar un pedido válido.

## 6. Pendiente (lo tienen que hacer ustedes)

- **Git**: el `.zip` no traía la carpeta `.git`. La pauta pide repositorio público, al menos 10 commits de ambos integrantes desde sus cuentas y una rama fusionada a `main`. Los commits deben hacerlos ustedes.
- **R3**: el README indica que la variante sorteada es solo **R2**. Si su variante también incluye R3 (máx. 5 tortas, 8 cajas y 3 mesas sin contar Entregados), hay que agregarla.
