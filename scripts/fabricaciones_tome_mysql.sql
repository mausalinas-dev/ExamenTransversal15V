-- =====================================================================
-- Fabricaciones Tomé - Base de datos (MySQL / MariaDB de XAMPP)
-- Crea la base de datos fabricaciones_tome, sus tablas y datos iniciales.
-- Ejecutar el script completo en phpMyAdmin (pestaña SQL).
-- =====================================================================

SET NAMES utf8mb4;
DROP DATABASE IF EXISTS fabricaciones_tome;
CREATE DATABASE fabricaciones_tome CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fabricaciones_tome;

-- ---------------------------------------------------------------------
-- Catálogos
-- ---------------------------------------------------------------------

-- Tipos de insumo: 1 = Bobina, 2 = Bolsa, 3 = Tubete
CREATE TABLE tipo_insumo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_insumo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_insumo_descripcion UNIQUE (descripcion)
);

-- Productos terminados que fabrica y vende la empresa
CREATE TABLE producto (
    id_producto      INT           NOT NULL AUTO_INCREMENT,
    nombre           VARCHAR(80)   NOT NULL,
    kg_por_unidad    DECIMAL(6,3)  NOT NULL,
    precio_unitario  INT           NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT uq_producto_nombre UNIQUE (nombre),
    CONSTRAINT ck_producto_kg CHECK (kg_por_unidad > 0),
    CONSTRAINT ck_producto_precio CHECK (precio_unitario > 0)
);

-- Clientes, identificados por su RUT
CREATE TABLE cliente (
    rut     VARCHAR(12)  NOT NULL,
    nombre  VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- ---------------------------------------------------------------------
-- Materia prima e insumos.
-- kilos se usa solo para Bobina; sin_logo se usa solo para Bolsa.
-- descripcion guarda el tipo de papel, de bolsa o de tubete.
-- ---------------------------------------------------------------------
CREATE TABLE insumo (
    id             INT            NOT NULL AUTO_INCREMENT,
    id_tipo        INT            NOT NULL,
    fecha_ingreso  DATE           NOT NULL,
    descripcion    VARCHAR(60)    NOT NULL,
    cantidad       INT            NOT NULL,
    kilos          DECIMAL(10,2)  NULL,
    sin_logo       BOOLEAN        NULL,
    CONSTRAINT pk_insumo PRIMARY KEY (id),
    CONSTRAINT fk_insumo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_insumo (id_tipo),
    CONSTRAINT ck_insumo_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_insumo_kilos CHECK (kilos > 0)
);

-- ---------------------------------------------------------------------
-- Producción diaria de productos terminados
-- ---------------------------------------------------------------------
CREATE TABLE produccion (
    id           INT            NOT NULL AUTO_INCREMENT,
    id_producto  INT            NOT NULL,
    fecha        DATE           NOT NULL,
    cantidad     INT            NOT NULL,
    kilos_merma  DECIMAL(10,2)  NOT NULL DEFAULT 0,
    CONSTRAINT pk_produccion PRIMARY KEY (id),
    CONSTRAINT fk_produccion_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
    CONSTRAINT ck_produccion_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_produccion_merma CHECK (kilos_merma >= 0)
);

-- ---------------------------------------------------------------------
-- Ventas. valor_unitario guarda el precio del momento de la venta.
-- ---------------------------------------------------------------------
CREATE TABLE venta (
    id              INT          NOT NULL AUTO_INCREMENT,
    id_producto     INT          NOT NULL,
    rut_cliente     VARCHAR(12)  NOT NULL,
    fecha           DATE         NOT NULL,
    cantidad        INT          NOT NULL,
    valor_unitario  INT          NOT NULL,
    medio_pago      VARCHAR(20)  NOT NULL,
    con_factura     BOOLEAN      NOT NULL,
    CONSTRAINT pk_venta PRIMARY KEY (id),
    CONSTRAINT fk_venta_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_venta_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_venta_valor CHECK (valor_unitario > 0),
    CONSTRAINT ck_venta_medio_pago CHECK (medio_pago IN ('Efectivo', 'Débito', 'Crédito', 'Transferencia'))
);

-- ---------------------------------------------------------------------
-- Datos iniciales
-- ---------------------------------------------------------------------
INSERT INTO tipo_insumo (id_tipo, descripcion) VALUES (1, 'Bobina');
INSERT INTO tipo_insumo (id_tipo, descripcion) VALUES (2, 'Bolsa');
INSERT INTO tipo_insumo (id_tipo, descripcion) VALUES (3, 'Tubete');

INSERT INTO producto (nombre, kg_por_unidad, precio_unitario) VALUES ('Papel higiénico x4', 0.400, 2500);
INSERT INTO producto (nombre, kg_por_unidad, precio_unitario) VALUES ('Papel higiénico jumbo', 1.200, 6500);
INSERT INTO producto (nombre, kg_por_unidad, precio_unitario) VALUES ('Toalla de papel x2', 0.350, 2800);
INSERT INTO producto (nombre, kg_por_unidad, precio_unitario) VALUES ('Servilletas x100', 0.150, 1200);

INSERT INTO cliente (rut, nombre) VALUES ('76123456-7', 'Minimarket El Puerto');
INSERT INTO cliente (rut, nombre) VALUES ('12345678-9', 'Juan Pérez');

INSERT INTO insumo (id_tipo, fecha_ingreso, descripcion, cantidad, kilos, sin_logo) VALUES (1, '2026-12-01', 'Tissue hoja doble', 4, 1800.00, NULL);
INSERT INTO insumo (id_tipo, fecha_ingreso, descripcion, cantidad, kilos, sin_logo) VALUES (2, '2026-12-02', 'Polietileno grande', 5000, NULL, FALSE);
INSERT INTO insumo (id_tipo, fecha_ingreso, descripcion, cantidad, kilos, sin_logo) VALUES (3, '2026-12-02', 'Tubete papel higiénico', 10000, NULL, NULL);

INSERT INTO produccion (id_producto, fecha, cantidad, kilos_merma) VALUES (1, '2026-12-03', 500, 12.50);
INSERT INTO produccion (id_producto, fecha, cantidad, kilos_merma) VALUES (3, '2026-12-03', 300, 0);
INSERT INTO produccion (id_producto, fecha, cantidad, kilos_merma) VALUES (4, '2026-12-04', 800, 4.00);

INSERT INTO venta (id_producto, rut_cliente, fecha, cantidad, valor_unitario, medio_pago, con_factura) VALUES (1, '76123456-7', '2026-12-05', 120, 2500, 'Transferencia', TRUE);
INSERT INTO venta (id_producto, rut_cliente, fecha, cantidad, valor_unitario, medio_pago, con_factura) VALUES (4, '12345678-9', '2026-12-06', 10, 1200, 'Débito', FALSE);
