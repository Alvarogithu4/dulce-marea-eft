# Modelo Entidad-Relación (MER) — Pastelería Dulce Marea (3FN)

## Diagrama Entidad-Relación

Versión gráfica: `MER_DulceMarea.png`

![MER Pastelería Dulce Marea](MER_DulceMarea.png)

## Tablas, claves y atributos

| Tabla | Clave Primaria (PK) | Claves Foráneas (FK) / Únicas (UQ) | Atributos |
| :--- | :--- | :--- | :--- |
| `tipo_pedido` | `id_tipo` (`INT`) | `UQ descripcion` | `descripcion VARCHAR(30)` (`1: Torta`, `2: Caja de cupcakes`, `3: Mesa de dulces`) |
| `estado_pedido` | `id_estado` (`INT`) | `UQ descripcion` | `descripcion VARCHAR(30)` (`1: Recibido`, `2: En preparación`, `3: Listo para retiro`, `4: Entregado`) |
| `cliente` | `id_cliente` (`INT AUTO_INCREMENT`) | `UQ rut` | `rut VARCHAR(10)`, `nombre_completo VARCHAR(100)`, `telefono CHAR(9)` |
| `pedido` | `id_pedido` (`INT AUTO_INCREMENT`) | `UQ codigo`, `FK id_tipo`, `FK id_estado`, `FK id_cliente` | Comunes: `codigo VARCHAR(8)`, `descripcion VARCHAR(100)`, `fecha_registro DATE`, `fecha_entrega DATE`, `cantidad_invitados INT`. Específicos Torta: `tamano`, `cantidad_pisos`, `mensaje`. Específicos Caja de cupcakes: `cantidad_unidades`, `cobertura`. Específicos Mesa de dulces: `cantidad_variedades`, `montaje`. |

## Cardinalidades y Normalización (3FN)

1. **CLIENTE (1) — (N) PEDIDO:** Un cliente puede encargar varios pedidos (hasta 4 según la regla sorteada **R2**); cada pedido pertenece exactamente a un cliente (`id_cliente`).
2. **TIPO_PEDIDO (1) — (N) PEDIDO:** Catálogo normalizado que evita redundancia textual del tipo de pedido (`Torta`, `Caja de cupcakes`, `Mesa de dulces`).
3. **ESTADO_PEDIDO (1) — (N) PEDIDO:** Catálogo normalizado que asegura el flujo de estados (`Recibido -> En preparación -> Listo para retiro -> Entregado`) y evita dependencias transitivas.
4. **Estrategia de herencia en tabla única (`pedido`):** Almacena los atributos comunes de la clase abstracta `Pedido` junto con las columnas específicas nulables de `Torta`, `CajaCupcakes` y `MesaDulces`.
5. **Integridad en base de datos:** El script `scripts/dulce_marea_mysql.sql` implementa restricciones `CHECK` para validar rangos numéricos, listas cerradas, fechas (`fecha_entrega > fecha_registro`), formato de código por tipo (`ck_pedido_formato_codigo`) y exclusividad de columnas propias por subtipo (`ck_pedido_datos_propios`).
