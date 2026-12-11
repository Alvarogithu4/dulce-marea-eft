# Pastelería Dulce Marea — Gestión de Pedidos por Encargo

Aplicación de escritorio en **Java 21 + JavaFX 21 + Maven + MySQL** para la Evaluación Final Transversal (EFT) de **DSY1102 — Programación Orientada a Objetos**.

**Grupo 3:** Alvaro Carrasco y Matías Zambrano  
**Variante aplicada:** Regla **R2** (máximo 4 pedidos por cliente)

## Arquitectura y estructura de paquetes

- `module-info.java`: descriptor de módulo Java con directivas `requires`, `opens` y `exports` para JavaFX y JDBC.
- `cl.duoc.dulcemarea`:
  - `App.java`: clase principal JavaFX que instancia las implementaciones concretas del DAO, las inyecta en los repositorios y carga `main-view.fxml`.
  - `Launcher.java`: punto de entrada auxiliar para ejecución directa desde NetBeans, IntelliJ IDEA o Maven.
- `cl.duoc.dulcemarea.model`:
  - `Pedido` (clase abstracta con validaciones de dominio, polimorfismo en `calcularPrecioTotal()` y sobrecarga `calcularPrecioTotal(double porcentajeDescuento)`).
  - `Torta`, `CajaCupcakes` y `MesaDulces` (subclases que especializan reglas de cálculo, prefijos de código y validaciones).
  - `Decorable` (interfaz con `obtenerDetalleDecoracion()`, implementada por `Torta` y `MesaDulces`, pero no por `CajaCupcakes`).
  - `Cliente` (validación de RUT chileno módulo 11, teléfono de 9 dígitos y colección tipada `List<Pedido>`).
  - `ReglaNegocioException` (excepción verificada para código duplicado o límite R2).
- `cl.duoc.dulcemarea.conexion`:
  - `ConexionBD`: centraliza URL, usuario, clave y métodos `getConnection()`, `cerrar(Connection)` y `probarConexion()`.
- `cl.duoc.dulcemarea.dao`:
  - Interfaces `PedidoDAO` y `ClienteDAO` con implementaciones JDBC `PedidoDAOImpl` y `ClienteDAOImpl` usando `PreparedStatement` parametrizado y verificación de filas afectadas.
- `cl.duoc.dulcemarea.repository`:
  - `PedidoRepository` y `ClienteRepository`: reciben las interfaces DAO por constructor y centralizan las reglas de negocio (código único y Regla R2). Los controladores solo interactúan con los repositorios.
- `cl.duoc.dulcemarea.controller`:
  - `MainController` y `FormularioController`: manejan eventos, filtrado en tiempo real sobre `ObservableList` / `FilteredList`, navegación modal, transferencia de datos y validaciones descriptivas.
- `src/main/resources/cl/duoc/dulcemarea/view/`:
  - `main-view.fxml`, `pedido-form-view.fxml` y `estilos.css`.
- `scripts/dulce_marea_mysql.sql`: script DDL y DML en 3FN con restricciones `CHECK` y datos ficticios iniciales.
- `docs/MER_DulceMarea.png` y `docs/MER_DulceMarea.md`: Modelo Entidad-Relación normalizado.

## Requisitos y ejecución

1. **Base de datos MySQL (8.0.16 o superior):**
   - Ejecuta `scripts/dulce_marea_mysql.sql` en MySQL Workbench o CLI para crear la base `dulce_marea`, sus tablas y datos ficticios.
   - Si tu usuario o contraseña local de MySQL difieren de `root` / clave vacía, actualízalos en `src/main/java/cl/duoc/dulcemarea/conexion/ConexionBD.java`.
2. **Ejecución con Maven (terminal, NetBeans o IntelliJ IDEA):**
   ```bash
   mvn clean javafx:run
   ```
   En **NetBeans**: *File → Open Project*, selecciona la carpeta `DulceMarea_EFT`, y ejecuta el proyecto (usa el plugin `javafx-maven-plugin`).

## Abrir y ejecutar en IntelliJ IDEA

1. *File → Open* y selecciona la carpeta `DulceMarea_EFT` (la que contiene `pom.xml`). Si pregunta, elige **Trust Project** y **Maven project**.
2. Espera a que Maven descargue las dependencias (barra inferior). Verifica en *File → Project Structure → Project* que el SDK sea **Java 21**.
3. Ejecuta el script `scripts/dulce_marea_mysql.sql` en MySQL Workbench y revisa usuario/clave en `ConexionBD.java`.
4. En la parte superior derecha elige una de las configuraciones ya incluidas y presiona ▶:
   - **DulceMarea (Maven javafx:run)**: la forma más segura.
   - **DulceMarea (Launcher)**: ejecuta directamente la clase `Launcher`.

## Cumplimiento de la ficha (C1 a C8 y R2)

| Condición | Dónde se cumple |
| :--- | :--- |
| C1 Elemento principal y tipos | `Pedido` (abstracta) → `Torta`, `CajaCupcakes`, `MesaDulces` |
| C2 Precio por tipo | `calcularPrecioTotal()` sobrescrito en cada subclase (+ sobrecarga con % de descuento) |
| C3 Comportamiento común | Interfaz `Decorable` en `Torta` y `MesaDulces` (no en `CajaCupcakes`) |
| C4 Entidad relacionada | `Cliente` (RUT válido, nombre, teléfono 9 dígitos) 1 → N `Pedido` |
| C5 Identificador único | `setCodigo()` valida `TOR/CUP/MES-0000`; `PedidoRepository` impide repetidos y cambios de código |
| C6 Estados en orden | Se registra en *Recibido*; al editar solo se mantiene o avanza al siguiente (`puedeCambiarAEstado`); botón **Avanzar estado** en la pantalla principal |
| C7 Validaciones | Setters del modelo + formulario con mensajes que indican qué corregir (fecha con `DatePicker` dd/MM/yyyy); `CHECK` en MySQL |
| C8 Datos ficticios | Script SQL con clientes y pedidos inventados, sin servicios externos |
| R2 | Máximo 4 pedidos por cliente (`PedidoRepository.validarMaximoPorCliente`) |

## Recomendaciones para la entrega en AVA (Git)

Recuerda que la pauta EFT evalúa el trabajo colaborativo en un repositorio público de Git con:
- Al menos **10 commits descriptivos** distribuidos entre ambos integrantes desde sus propias cuentas.
- Al menos **una rama de desarrollo** (por ejemplo `feature/persistencia-mysql` o `feature/interfaz-javafx`) fusionada a `main`.
- Subir a AVA el ZIP incluyendo la carpeta `.git` (sin `target/`) junto a la URL del repositorio público.
