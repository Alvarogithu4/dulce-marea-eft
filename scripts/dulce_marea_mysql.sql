-- ============================================================================
-- Pastelería Dulce Marea — Script DDL y DML (MySQL 8.0.16+)
-- Modelo normalizado en 3FN para gestión de pedidos por encargo
-- Asignatura: DSY1102 - Programación Orientada a Objetos (EFT)
-- ============================================================================

-- Asegura que las tildes y la ñ (Pequeña, Temático, Básico) se guarden bien
-- aunque la consola o el cliente estén configurados con otra codificación.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS dulce_marea;
CREATE DATABASE dulce_marea CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE dulce_marea;

-- Catálogo de tipos de pedido
CREATE TABLE tipo_pedido (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_pedido PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_pedido_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados del pedido (en orden del flujo de negocio)
CREATE TABLE estado_pedido (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_pedido PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_pedido_descripcion UNIQUE (descripcion)
);

-- Entidad Cliente
CREATE TABLE cliente (
    id_cliente       INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Entidad Pedido (estrategia de herencia en tabla única con validación estricta por tipo)
CREATE TABLE pedido (
    id_pedido            INT           NOT NULL AUTO_INCREMENT,
    id_tipo              INT           NOT NULL,
    codigo               VARCHAR(8)    NOT NULL,
    descripcion          VARCHAR(100)  NOT NULL,
    fecha_registro       DATE          NOT NULL,
    fecha_entrega        DATE          NOT NULL,
    cantidad_invitados   INT           NOT NULL,
    id_estado            INT           NOT NULL DEFAULT 1,
    id_cliente           INT           NOT NULL,
    -- Atributos específicos de Torta (id_tipo = 1)
    tamano               VARCHAR(10)   NULL,
    cantidad_pisos       INT           NULL,
    mensaje              VARCHAR(40)   NULL,
    -- Atributos específicos de Caja de cupcakes (id_tipo = 2)
    cantidad_unidades    INT           NULL,
    cobertura            VARCHAR(15)   NULL,
    -- Atributos específicos de Mesa de dulces (id_tipo = 3)
    cantidad_variedades  INT           NULL,
    montaje              VARCHAR(15)   NULL,

    CONSTRAINT pk_pedido PRIMARY KEY (id_pedido),
    CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
    CONSTRAINT fk_pedido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pedido (id_tipo),
    CONSTRAINT fk_pedido_estado FOREIGN KEY (id_estado) REFERENCES estado_pedido (id_estado),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),

    CONSTRAINT ck_pedido_fechas CHECK (fecha_entrega > fecha_registro),
    CONSTRAINT ck_pedido_invitados CHECK (cantidad_invitados BETWEEN 1 AND 300),
    CONSTRAINT ck_pedido_tamano CHECK (tamano IN ('Pequeña', 'Mediana', 'Grande')),
    CONSTRAINT ck_pedido_pisos CHECK (cantidad_pisos BETWEEN 1 AND 3),
    CONSTRAINT ck_pedido_unidades CHECK (cantidad_unidades BETWEEN 6 AND 48),
    CONSTRAINT ck_pedido_cobertura CHECK (cobertura IN ('Crema', 'Fondant', 'Ganache')),
    CONSTRAINT ck_pedido_variedades CHECK (cantidad_variedades BETWEEN 3 AND 12),
    CONSTRAINT ck_pedido_montaje CHECK (montaje IN ('Básico', 'Temático')),

    -- Formato de código según tipo: TOR-0001, CUP-0001 o MES-0001
    CONSTRAINT ck_pedido_formato_codigo CHECK (
        (id_tipo = 1 AND codigo REGEXP '^TOR-[0-9]{4}$')
        OR (id_tipo = 2 AND codigo REGEXP '^CUP-[0-9]{4}$')
        OR (id_tipo = 3 AND codigo REGEXP '^MES-[0-9]{4}$')
    ),

    -- Cada tipo completa solo sus columnas propias (mensaje es opcional en Torta)
    CONSTRAINT ck_pedido_datos_propios CHECK (
        (id_tipo = 1 AND tamano IS NOT NULL AND cantidad_pisos IS NOT NULL
            AND cantidad_unidades IS NULL AND cobertura IS NULL
            AND cantidad_variedades IS NULL AND montaje IS NULL)
        OR (id_tipo = 2 AND cantidad_unidades IS NOT NULL AND cobertura IS NOT NULL
            AND tamano IS NULL AND cantidad_pisos IS NULL AND mensaje IS NULL
            AND cantidad_variedades IS NULL AND montaje IS NULL)
        OR (id_tipo = 3 AND cantidad_variedades IS NOT NULL AND montaje IS NOT NULL
            AND tamano IS NULL AND cantidad_pisos IS NULL AND mensaje IS NULL
            AND cantidad_unidades IS NULL AND cobertura IS NULL)
    )
);

-- ============================================================================
-- Carga de catálogos
-- ============================================================================
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES
    (1, 'Torta'),
    (2, 'Caja de cupcakes'),
    (3, 'Mesa de dulces');

INSERT INTO estado_pedido (id_estado, descripcion) VALUES
    (1, 'Recibido'),
    (2, 'En preparación'),
    (3, 'Listo para retiro'),
    (4, 'Entregado');

-- ============================================================================
-- Datos ficticios iniciales de prueba
-- ============================================================================
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
    ('15432890-4', 'Camila Fuentes Vega', '984512369'),
    ('18765432-7', 'Diego Morales Paredes', '973214580'),
    ('16234567-2', 'Valentina Castro Reyes', '961487523');

INSERT INTO pedido (
    id_tipo, codigo, descripcion, fecha_registro, fecha_entrega, cantidad_invitados,
    id_estado, id_cliente, tamano, cantidad_pisos, mensaje
) VALUES (
    1, 'TOR-0001', 'Torta bizcocho frambuesa crema para cumpleaños',
    '2026-12-11', '2026-12-20', 35,
    1, (SELECT id_cliente FROM cliente WHERE rut = '15432890-4'),
    'Mediana', 2, 'Feliz Cumpleaños Sofía'
);

INSERT INTO pedido (
    id_tipo, codigo, descripcion, fecha_registro, fecha_entrega, cantidad_invitados,
    id_estado, id_cliente, cantidad_unidades, cobertura
) VALUES (
    2, 'CUP-0010', 'Caja surtida chocolate y vainilla para bautizo',
    '2026-12-11', '2026-12-18', 24,
    2, (SELECT id_cliente FROM cliente WHERE rut = '15432890-4'),
    24, 'Fondant'
);

INSERT INTO pedido (
    id_tipo, codigo, descripcion, fecha_registro, fecha_entrega, cantidad_invitados,
    id_estado, id_cliente, cantidad_variedades, montaje
) VALUES (
    3, 'MES-0245', 'Mesa de dulces temática marina para matrimonio civil',
    '2026-12-11', '2026-12-28', 80,
    3, (SELECT id_cliente FROM cliente WHERE rut = '18765432-7'),
    8, 'Temático'
);

INSERT INTO pedido (
    id_tipo, codigo, descripcion, fecha_registro, fecha_entrega, cantidad_invitados,
    id_estado, id_cliente, tamano, cantidad_pisos, mensaje
) VALUES (
    1, 'TOR-0002', 'Torta tres leches aniversario familiar',
    '2026-12-01', '2026-12-10', 50,
    4, (SELECT id_cliente FROM cliente WHERE rut = '16234567-2'),
    'Grande', 3, 'Felices 25 años'
);
