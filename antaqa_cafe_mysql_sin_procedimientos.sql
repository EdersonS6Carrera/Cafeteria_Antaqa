-- ============================================================================
-- BASE DE DATOS: ANTAQA CAFE DE ESPECIALIDAD
-- Motor objetivo: MySQL 8.0.16 o superior
-- Fuente de diseño: secciones 1.2, 1.4 y 1.5 del documento del proyecto.
--
-- Alcance:
--   * 13 tablas del modelo.
--   * Claves primarias y foraneas.
--   * Cardinalidades 1:N y 1:0..1.
--   * Restricciones NOT NULL, UNIQUE, CHECK y ON DELETE RESTRICT.
--   * Control declarativo de una sola atencion activa por mesa.
--   * Control declarativo de un solo turno abierto por cajero.
--
-- No contiene procedimientos almacenados, funciones, triggers ni vistas.
-- IMPORTANTE: el bloque DROP TABLE elimina las tablas existentes del esquema.
-- ============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS antaqa_cafe
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE antaqa_cafe;

-- ============================================================================
-- 1. ELIMINACION CONTROLADA PARA PERMITIR REEJECUTAR EL SCRIPT
-- ============================================================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS comprobante;
DROP TABLE IF EXISTS pago;
DROP TABLE IF EXISTS turno_caja;
DROP TABLE IF EXISTS metodo_pago;
DROP TABLE IF EXISTS comanda;
DROP TABLE IF EXISTS pedido_detalle;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS atencion;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria_producto;
DROP TABLE IF EXISTS mesa;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS rol;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 2. TABLAS DE SEGURIDAD Y CATALOGOS
-- ============================================================================

CREATE TABLE rol (
    id_rol SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_rol
        PRIMARY KEY (id_rol),

    CONSTRAINT uq_rol_nombre
        UNIQUE (nombre),

    CONSTRAINT chk_rol_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),

    CONSTRAINT chk_rol_activo
        CHECK (activo IN (0, 1))
) ENGINE = InnoDB;


CREATE TABLE usuario (
    id_usuario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_rol SMALLINT UNSIGNED NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni CHAR(8) NOT NULL,
    telefono VARCHAR(15) NULL,
    correo VARCHAR(120) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    foto_url VARCHAR(500) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_usuario
        PRIMARY KEY (id_usuario),

    CONSTRAINT uq_usuario_dni
        UNIQUE (dni),

    CONSTRAINT uq_usuario_correo
        UNIQUE (correo),

    CONSTRAINT uq_usuario_username
        UNIQUE (username),

    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol)
        REFERENCES rol (id_rol)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_usuario_nombres
        CHECK (CHAR_LENGTH(TRIM(nombres)) > 0),

    CONSTRAINT chk_usuario_apellidos
        CHECK (CHAR_LENGTH(TRIM(apellidos)) > 0),

    CONSTRAINT chk_usuario_dni
        CHECK (dni REGEXP '^[0-9]{8}$'),

    CONSTRAINT chk_usuario_username
        CHECK (CHAR_LENGTH(TRIM(username)) >= 4),

    CONSTRAINT chk_usuario_correo
        CHECK (CHAR_LENGTH(TRIM(correo)) > 0),

    CONSTRAINT chk_usuario_password_hash
        CHECK (CHAR_LENGTH(TRIM(password_hash)) > 0),

    CONSTRAINT chk_usuario_activo
        CHECK (activo IN (0, 1)),

    INDEX idx_usuario_rol (id_rol),
    INDEX idx_usuario_activo (activo)
) ENGINE = InnoDB;


CREATE TABLE mesa (
    id_mesa BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    numero SMALLINT UNSIGNED NOT NULL,
    capacidad SMALLINT UNSIGNED NOT NULL,
    ubicacion VARCHAR(120) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_mesa
        PRIMARY KEY (id_mesa),

    CONSTRAINT uq_mesa_codigo
        UNIQUE (codigo),

    -- Se agrega tambien unicidad al numero por el criterio HU-11 CA-02.
    CONSTRAINT uq_mesa_numero
        UNIQUE (numero),

    CONSTRAINT chk_mesa_codigo
        CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),

    CONSTRAINT chk_mesa_numero
        CHECK (numero > 0),

    CONSTRAINT chk_mesa_capacidad
        CHECK (capacidad > 0),

    CONSTRAINT chk_mesa_activo
        CHECK (activo IN (0, 1))
) ENGINE = InnoDB;


CREATE TABLE categoria_producto (
    id_categoria BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_categoria_producto
        PRIMARY KEY (id_categoria),

    CONSTRAINT uq_categoria_producto_nombre
        UNIQUE (nombre),

    CONSTRAINT chk_categoria_producto_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),

    CONSTRAINT chk_categoria_producto_activo
        CHECK (activo IN (0, 1))
) ENGINE = InnoDB;


CREATE TABLE producto (
    id_producto BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_categoria BIGINT UNSIGNED NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500) NULL,
    precio DECIMAL(10, 2) NOT NULL,
    imagen_url VARCHAR(500) NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_producto
        PRIMARY KEY (id_producto),

    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (id_categoria)
        REFERENCES categoria_producto (id_categoria)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_producto_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),

    CONSTRAINT chk_producto_precio
        CHECK (precio >= 0),

    CONSTRAINT chk_producto_disponible
        CHECK (disponible IN (0, 1)),

    CONSTRAINT chk_producto_activo
        CHECK (activo IN (0, 1)),

    -- Un producto desactivado no puede continuar disponible para nuevos pedidos.
    CONSTRAINT chk_producto_activo_disponible
        CHECK (activo = TRUE OR disponible = FALSE),

    INDEX idx_producto_categoria (id_categoria),
    INDEX idx_producto_catalogo (activo, disponible),
    INDEX idx_producto_nombre (nombre)
) ENGINE = InnoDB;


CREATE TABLE metodo_pago (
    id_metodo_pago SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(40) NOT NULL,
    requiere_referencia BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_metodo_pago
        PRIMARY KEY (id_metodo_pago),

    CONSTRAINT uq_metodo_pago_nombre
        UNIQUE (nombre),

    CONSTRAINT chk_metodo_pago_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),

    CONSTRAINT chk_metodo_pago_referencia
        CHECK (requiere_referencia IN (0, 1)),

    CONSTRAINT chk_metodo_pago_activo
        CHECK (activo IN (0, 1))
) ENGINE = InnoDB;

-- ============================================================================
-- 3. TABLAS DEL PROCESO DE ATENCION Y PEDIDOS
-- ============================================================================

CREATE TABLE atencion (
    id_atencion BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_mesero BIGINT UNSIGNED NOT NULL,
    id_mesa BIGINT UNSIGNED NULL,
    tipo_atencion ENUM('MESA', 'PARA_LLEVAR') NOT NULL,
    estado ENUM(
        'ABIERTA',
        'PENDIENTE_COBRO',
        'PAGADA',
        'FINALIZADA',
        'ANULADA'
    ) NOT NULL DEFAULT 'ABIERTA',
    fecha_apertura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_solicitud_cobro DATETIME NULL,
    fecha_cierre DATETIME NULL,

    -- Columna tecnica para implementar una restriccion UNIQUE parcial:
    -- una mesa solo puede tener una atencion no finalizada a la vez.
    id_mesa_atencion_activa BIGINT UNSIGNED
        GENERATED ALWAYS AS (
            CASE
                WHEN id_mesa IS NOT NULL
                 AND estado IN ('ABIERTA', 'PENDIENTE_COBRO', 'PAGADA')
                THEN id_mesa
                ELSE NULL
            END
        ) STORED,

    CONSTRAINT pk_atencion
        PRIMARY KEY (id_atencion),

    CONSTRAINT uq_atencion_mesa_activa
        UNIQUE (id_mesa_atencion_activa),

    CONSTRAINT fk_atencion_mesero
        FOREIGN KEY (id_mesero)
        REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_atencion_mesa
        FOREIGN KEY (id_mesa)
        REFERENCES mesa (id_mesa)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_atencion_tipo_mesa
        CHECK (
            (tipo_atencion = 'MESA' AND id_mesa IS NOT NULL)
            OR
            (tipo_atencion = 'PARA_LLEVAR' AND id_mesa IS NULL)
        ),

    CONSTRAINT chk_atencion_fechas
        CHECK (
            (fecha_solicitud_cobro IS NULL OR fecha_solicitud_cobro >= fecha_apertura)
            AND
            (fecha_cierre IS NULL OR fecha_cierre >= fecha_apertura)
            AND
            (
                fecha_solicitud_cobro IS NULL
                OR fecha_cierre IS NULL
                OR fecha_cierre >= fecha_solicitud_cobro
            )
        ),

    CONSTRAINT chk_atencion_estado_fechas
        CHECK (
            (estado = 'ABIERTA'
                AND fecha_solicitud_cobro IS NULL
                AND fecha_cierre IS NULL)
            OR
            (estado = 'PENDIENTE_COBRO'
                AND fecha_solicitud_cobro IS NOT NULL
                AND fecha_cierre IS NULL)
            OR
            (estado = 'PAGADA'
                AND fecha_solicitud_cobro IS NOT NULL
                AND fecha_cierre IS NULL)
            OR
            (estado = 'FINALIZADA'
                AND fecha_solicitud_cobro IS NOT NULL
                AND fecha_cierre IS NOT NULL)
            OR
            (estado = 'ANULADA'
                AND fecha_cierre IS NOT NULL)
        ),

    INDEX idx_atencion_mesero (id_mesero),
    INDEX idx_atencion_mesa (id_mesa),
    INDEX idx_atencion_estado (estado),
    INDEX idx_atencion_fecha_apertura (fecha_apertura)
) ENGINE = InnoDB;


CREATE TABLE pedido (
    id_pedido BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_atencion BIGINT UNSIGNED NOT NULL,
    estado ENUM('BORRADOR', 'CONFIRMADO', 'ANULADO') NOT NULL DEFAULT 'BORRADOR',
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_confirmacion DATETIME NULL,

    CONSTRAINT pk_pedido
        PRIMARY KEY (id_pedido),

    CONSTRAINT fk_pedido_atencion
        FOREIGN KEY (id_atencion)
        REFERENCES atencion (id_atencion)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_pedido_fechas
        CHECK (
            fecha_confirmacion IS NULL
            OR fecha_confirmacion >= fecha_creacion
        ),

    CONSTRAINT chk_pedido_estado_confirmacion
        CHECK (
            (estado = 'BORRADOR' AND fecha_confirmacion IS NULL)
            OR
            (estado = 'CONFIRMADO' AND fecha_confirmacion IS NOT NULL)
            OR
            (estado = 'ANULADO')
        ),

    INDEX idx_pedido_atencion (id_atencion),
    INDEX idx_pedido_estado (estado),
    INDEX idx_pedido_fecha_creacion (fecha_creacion)
) ENGINE = InnoDB;


CREATE TABLE pedido_detalle (
    id_pedido_detalle BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_pedido BIGINT UNSIGNED NOT NULL,
    id_producto BIGINT UNSIGNED NOT NULL,

    -- Snapshot del nombre para conservar el detalle historico aunque el
    -- administrador cambie posteriormente el nombre del producto.
    nombre_producto VARCHAR(120) NOT NULL,

    cantidad SMALLINT UNSIGNED NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    observacion VARCHAR(500) NULL,

    CONSTRAINT pk_pedido_detalle
        PRIMARY KEY (id_pedido_detalle),

    CONSTRAINT fk_pedido_detalle_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido (id_pedido)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_pedido_detalle_producto
        FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_pedido_detalle_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre_producto)) > 0),

    CONSTRAINT chk_pedido_detalle_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_pedido_detalle_precio
        CHECK (precio_unitario >= 0),

    INDEX idx_pedido_detalle_pedido (id_pedido),
    INDEX idx_pedido_detalle_producto (id_producto)
) ENGINE = InnoDB;


CREATE TABLE comanda (
    id_comanda BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_pedido BIGINT UNSIGNED NOT NULL,
    estado ENUM(
        'PENDIENTE',
        'ACEPTADA',
        'EN_PREPARACION',
        'LISTA',
        'ENTREGADA'
    ) NOT NULL DEFAULT 'PENDIENTE',
    id_usuario_cocina BIGINT UNSIGNED NULL,
    id_usuario_entrega BIGINT UNSIGNED NULL,
    fecha_generacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aceptacion DATETIME NULL,
    fecha_inicio_preparacion DATETIME NULL,
    fecha_lista DATETIME NULL,
    fecha_entrega DATETIME NULL,

    CONSTRAINT pk_comanda
        PRIMARY KEY (id_comanda),

    -- Cardinalidad Pedido 1 : 0..1 Comanda.
    CONSTRAINT uq_comanda_pedido
        UNIQUE (id_pedido),

    CONSTRAINT fk_comanda_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido (id_pedido)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_comanda_usuario_cocina
        FOREIGN KEY (id_usuario_cocina)
        REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_comanda_usuario_entrega
        FOREIGN KEY (id_usuario_entrega)
        REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_comanda_secuencia_fechas
        CHECK (
            (fecha_aceptacion IS NULL OR fecha_aceptacion >= fecha_generacion)
            AND
            (
                fecha_inicio_preparacion IS NULL
                OR (
                    fecha_aceptacion IS NOT NULL
                    AND fecha_inicio_preparacion >= fecha_aceptacion
                )
            )
            AND
            (
                fecha_lista IS NULL
                OR (
                    fecha_inicio_preparacion IS NOT NULL
                    AND fecha_lista >= fecha_inicio_preparacion
                )
            )
            AND
            (
                fecha_entrega IS NULL
                OR (
                    fecha_lista IS NOT NULL
                    AND fecha_entrega >= fecha_lista
                )
            )
        ),

    CONSTRAINT chk_comanda_estado_datos
        CHECK (
            (estado = 'PENDIENTE'
                AND id_usuario_cocina IS NULL
                AND id_usuario_entrega IS NULL
                AND fecha_aceptacion IS NULL
                AND fecha_inicio_preparacion IS NULL
                AND fecha_lista IS NULL
                AND fecha_entrega IS NULL)
            OR
            (estado = 'ACEPTADA'
                AND id_usuario_cocina IS NOT NULL
                AND id_usuario_entrega IS NULL
                AND fecha_aceptacion IS NOT NULL
                AND fecha_inicio_preparacion IS NULL
                AND fecha_lista IS NULL
                AND fecha_entrega IS NULL)
            OR
            (estado = 'EN_PREPARACION'
                AND id_usuario_cocina IS NOT NULL
                AND id_usuario_entrega IS NULL
                AND fecha_aceptacion IS NOT NULL
                AND fecha_inicio_preparacion IS NOT NULL
                AND fecha_lista IS NULL
                AND fecha_entrega IS NULL)
            OR
            (estado = 'LISTA'
                AND id_usuario_cocina IS NOT NULL
                AND id_usuario_entrega IS NULL
                AND fecha_aceptacion IS NOT NULL
                AND fecha_inicio_preparacion IS NOT NULL
                AND fecha_lista IS NOT NULL
                AND fecha_entrega IS NULL)
            OR
            (estado = 'ENTREGADA'
                AND id_usuario_cocina IS NOT NULL
                AND id_usuario_entrega IS NOT NULL
                AND fecha_aceptacion IS NOT NULL
                AND fecha_inicio_preparacion IS NOT NULL
                AND fecha_lista IS NOT NULL
                AND fecha_entrega IS NOT NULL)
        ),

    INDEX idx_comanda_estado (estado),
    INDEX idx_comanda_usuario_cocina (id_usuario_cocina),
    INDEX idx_comanda_usuario_entrega (id_usuario_entrega),
    INDEX idx_comanda_fecha_generacion (fecha_generacion)
) ENGINE = InnoDB;

-- ============================================================================
-- 4. TABLAS DEL PROCESO DE CAJA, PAGOS Y COMPROBANTES
-- ============================================================================

CREATE TABLE turno_caja (
    id_turno_caja BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_cajero BIGINT UNSIGNED NOT NULL,
    fecha_hora_apertura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    monto_apertura DECIMAL(12, 2) NOT NULL,
    fecha_hora_cierre DATETIME NULL,
    monto_cierre DECIMAL(12, 2) NULL,
    estado ENUM('ABIERTO', 'CERRADO') NOT NULL DEFAULT 'ABIERTO',

    -- Columna tecnica para implementar una restriccion UNIQUE parcial:
    -- cada cajero puede tener como maximo un turno ABIERTO.
    id_cajero_turno_abierto BIGINT UNSIGNED
        GENERATED ALWAYS AS (
            CASE
                WHEN estado = 'ABIERTO' THEN id_cajero
                ELSE NULL
            END
        ) STORED,

    CONSTRAINT pk_turno_caja
        PRIMARY KEY (id_turno_caja),

    CONSTRAINT uq_turno_caja_cajero_abierto
        UNIQUE (id_cajero_turno_abierto),

    CONSTRAINT fk_turno_caja_cajero
        FOREIGN KEY (id_cajero)
        REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_turno_caja_monto_apertura
        CHECK (monto_apertura >= 0),

    CONSTRAINT chk_turno_caja_estado_cierre
        CHECK (
            (estado = 'ABIERTO'
                AND fecha_hora_cierre IS NULL
                AND monto_cierre IS NULL)
            OR
            (estado = 'CERRADO'
                AND fecha_hora_cierre IS NOT NULL
                AND monto_cierre IS NOT NULL
                AND monto_cierre >= 0
                AND fecha_hora_cierre >= fecha_hora_apertura)
        ),

    INDEX idx_turno_caja_cajero (id_cajero),
    INDEX idx_turno_caja_estado (estado),
    INDEX idx_turno_caja_fecha_apertura (fecha_hora_apertura)
) ENGINE = InnoDB;


CREATE TABLE pago (
    id_pago BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_atencion BIGINT UNSIGNED NOT NULL,
    id_turno_caja BIGINT UNSIGNED NOT NULL,
    id_metodo_pago SMALLINT UNSIGNED NOT NULL,
    monto DECIMAL(12, 2) NOT NULL,
    monto_recibido DECIMAL(12, 2) NULL,
    vuelto DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    referencia VARCHAR(120) NULL,
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_pago
        PRIMARY KEY (id_pago),

    CONSTRAINT fk_pago_atencion
        FOREIGN KEY (id_atencion)
        REFERENCES atencion (id_atencion)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_pago_turno_caja
        FOREIGN KEY (id_turno_caja)
        REFERENCES turno_caja (id_turno_caja)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_pago_metodo_pago
        FOREIGN KEY (id_metodo_pago)
        REFERENCES metodo_pago (id_metodo_pago)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_pago_monto
        CHECK (monto > 0),

    CONSTRAINT chk_pago_monto_recibido
        CHECK (
            monto_recibido IS NULL
            OR monto_recibido >= monto
        ),

    CONSTRAINT chk_pago_vuelto
        CHECK (vuelto >= 0),

    CONSTRAINT chk_pago_calculo_vuelto
        CHECK (
            (monto_recibido IS NULL AND vuelto = 0.00)
            OR
            (
                monto_recibido IS NOT NULL
                AND vuelto = monto_recibido - monto
            )
        ),

    INDEX idx_pago_atencion (id_atencion),
    INDEX idx_pago_turno_caja (id_turno_caja),
    INDEX idx_pago_metodo_pago (id_metodo_pago),
    INDEX idx_pago_fecha (fecha_pago)
) ENGINE = InnoDB;


CREATE TABLE comprobante (
    id_comprobante BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_atencion BIGINT UNSIGNED NOT NULL,
    id_cajero BIGINT UNSIGNED NOT NULL,
    tipo_comprobante ENUM('BOLETA', 'FACTURA') NOT NULL,
    serie VARCHAR(10) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    numero_documento_cliente VARCHAR(11) NULL,
    nombre_razon_social VARCHAR(180) NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    igv DECIMAL(12, 2) NOT NULL,
    total DECIMAL(12, 2) NOT NULL,
    fecha_emision DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_comprobante
        PRIMARY KEY (id_comprobante),

    -- Cardinalidad Atencion 1 : 0..1 Comprobante.
    CONSTRAINT uq_comprobante_atencion
        UNIQUE (id_atencion),

    CONSTRAINT uq_comprobante_serie_numero
        UNIQUE (serie, numero),

    CONSTRAINT fk_comprobante_atencion
        FOREIGN KEY (id_atencion)
        REFERENCES atencion (id_atencion)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT fk_comprobante_cajero
        FOREIGN KEY (id_cajero)
        REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,

    CONSTRAINT chk_comprobante_serie
        CHECK (CHAR_LENGTH(TRIM(serie)) > 0),

    CONSTRAINT chk_comprobante_numero
        CHECK (CHAR_LENGTH(TRIM(numero)) > 0),

    CONSTRAINT chk_comprobante_documento
        CHECK (
            numero_documento_cliente IS NULL
            OR numero_documento_cliente REGEXP '^[0-9]{8,11}$'
        ),

    -- Para factura se requiere RUC de 11 digitos y razon social.
    CONSTRAINT chk_comprobante_factura_cliente
        CHECK (
            tipo_comprobante <> 'FACTURA'
            OR
            (
                numero_documento_cliente IS NOT NULL
                AND numero_documento_cliente REGEXP '^[0-9]{11}$'
                AND nombre_razon_social IS NOT NULL
                AND CHAR_LENGTH(TRIM(nombre_razon_social)) > 0
            )
        ),

    CONSTRAINT chk_comprobante_importes
        CHECK (
            subtotal >= 0
            AND igv >= 0
            AND total >= 0
            AND total = subtotal + igv
        ),

    INDEX idx_comprobante_cajero (id_cajero),
    INDEX idx_comprobante_fecha_emision (fecha_emision)
) ENGINE = InnoDB;

-- ============================================================================
-- 5. DATOS MAESTROS INICIALES
-- ============================================================================

INSERT INTO rol (nombre, descripcion, activo) VALUES
    ('ADMINISTRADOR', 'Gestiona usuarios, roles, productos y mesas.', TRUE),
    ('MESERO', 'Inicia atenciones, registra pedidos y entrega comandas.', TRUE),
    ('COCINA', 'Acepta, prepara y marca las comandas como listas.', TRUE),
    ('CAJERO', 'Abre y cierra caja, registra pagos y comprobantes.', TRUE);

INSERT INTO metodo_pago (nombre, requiere_referencia, activo) VALUES
    ('EFECTIVO', FALSE, TRUE),
    ('TARJETA', TRUE, TRUE),
    ('YAPE', TRUE, TRUE),
    ('PLIN', TRUE, TRUE);

INSERT INTO usuario (
    id_rol, nombres, apellidos, dni, telefono, correo, username, password_hash, activo
) VALUES
    ((SELECT id_rol FROM rol WHERE nombre = 'ADMINISTRADOR'), 'Admin', 'Antaqa', '70000001', '999111001', 'admin@antaqa.local', 'admin', '$2a$10$pnQ.DM1PjUEBmJYyHoMEXuybHNAZFpOfSRKBhzw6Y9DhLJ9iXs/yG', TRUE),
    ((SELECT id_rol FROM rol WHERE nombre = 'MESERO'), 'Mateo', 'Quispe', '70000002', '999111002', 'mesero@antaqa.local', 'mesero', '$2a$10$.p0JGT.KEj2xuvSU.clExOgABQ4P48xI9t/b76FeehqjBD4FTneni', TRUE),
    ((SELECT id_rol FROM rol WHERE nombre = 'COCINA'), 'Rosa', 'Huaman', '70000003', '999111003', 'cocina@antaqa.local', 'cocina', '$2a$10$dzwe5qAQu0twXx5SvYkFJuzBdRKvokYxWBYmS5aeCK3rdJiX6B//e', TRUE),
    ((SELECT id_rol FROM rol WHERE nombre = 'CAJERO'), 'Diego', 'Salas', '70000004', '999111004', 'cajero@antaqa.local', 'cajero', '$2a$10$FZDXA2ktsD58WsD4DsobTeo2L.yDZtOZEd5BdvZcNiP0Ulr2D9Z1a', TRUE);

INSERT INTO mesa (codigo, numero, capacidad, ubicacion, activo) VALUES
    ('M-01', 1, 2, 'Salon principal', TRUE),
    ('M-02', 2, 4, 'Salon principal', TRUE),
    ('M-03', 3, 4, 'Ventana', TRUE),
    ('M-04', 4, 6, 'Terraza', TRUE),
    ('B-01', 5, 2, 'Barra', TRUE);

INSERT INTO categoria_producto (nombre, descripcion, activo) VALUES
    ('Cafe de especialidad', 'Bebidas calientes y frias a base de cafe.', TRUE),
    ('Bebidas frias', 'Refrescos, infusiones frias y jugos.', TRUE),
    ('Pasteleria', 'Postres y acompanamientos.', TRUE),
    ('Desayunos', 'Opciones saladas y dulces para la manana.', TRUE);

INSERT INTO producto (id_categoria, nombre, descripcion, precio, imagen_url, disponible, activo) VALUES
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Cafe de especialidad'), 'Americano', 'Cafe filtrado con agua caliente.', 8.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Cafe de especialidad'), 'Capuccino', 'Espresso con leche texturizada.', 12.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Cafe de especialidad'), 'Latte vainilla', 'Latte con jarabe de vainilla.', 14.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Bebidas frias'), 'Cold brew', 'Cafe frio de extraccion lenta.', 13.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Bebidas frias'), 'Limonada herbal', 'Limonada con hierbas frescas.', 10.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Pasteleria'), 'Brownie cacao', 'Brownie humedo de cacao.', 9.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Pasteleria'), 'Cheesecake frutos rojos', 'Porcion de cheesecake artesanal.', 15.00, NULL, TRUE, TRUE),
    ((SELECT id_categoria FROM categoria_producto WHERE nombre = 'Desayunos'), 'Tostada palta', 'Pan artesanal, palta y huevo.', 18.00, NULL, TRUE, TRUE);

-- Credenciales iniciales para pruebas:
-- admin/admin123, mesero/mesero123, cocina/cocina123, cajero/cajero123.

-- ============================================================================
-- 6. REGLAS TRANSACCIONALES QUE DEBE VALIDAR SPRING BOOT
-- ============================================================================
--
-- Estas reglas dependen de varias filas o de valores de otras tablas y no pueden
-- garantizarse completamente mediante CHECK/FK/UNIQUE en MySQL sin utilizar
-- triggers o procedimientos, los cuales fueron excluidos de este script:
--
-- 1) Verificar que el id_mesero corresponda a un usuario activo con rol MESERO.
-- 2) Verificar que el id_cajero corresponda a un usuario activo con rol CAJERO.
-- 3) Verificar que id_usuario_cocina tenga rol COCINA y que id_usuario_entrega
--    tenga rol MESERO.
-- 4) No iniciar una atencion en una mesa desactivada.
-- 5) No agregar productos desactivados o no disponibles a nuevos pedidos.
-- 6) Exigir al menos un detalle antes de confirmar un pedido.
-- 7) Impedir INSERT/UPDATE/DELETE de detalles cuando el pedido ya este confirmado.
-- 8) Crear exactamente una comanda al confirmar un pedido.
-- 9) Validar las transiciones de estado en su orden permitido.
-- 10) No solicitar cobro si existen pedidos en BORRADOR o comandas sin finalizar.
-- 11) Registrar pagos solamente cuando el turno de caja este ABIERTO.
-- 12) Exigir referencia cuando metodo_pago.requiere_referencia = TRUE.
-- 13) Permitir monto_recibido y vuelto solamente para EFECTIVO.
-- 14) Evitar que la suma de pagos exceda el total calculado de la atencion.
-- 15) Marcar la atencion PAGADA cuando la suma de pagos cubra el total.
-- 16) Registrar comprobante solamente para una atencion completamente pagada.
-- 17) Copiar producto.nombre a pedido_detalle.nombre_producto al agregar el item.
--
-- Todas esas validaciones deben ejecutarse dentro de transacciones en la capa de
-- servicio de Spring Boot para evitar condiciones de carrera.
-- ============================================================================
