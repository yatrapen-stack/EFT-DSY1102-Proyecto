-- =====================================================================
-- Gestor de Gimnasio - Base de datos (MySQL 8)
-- Crea la base de datos gimnasio, sus tablas y datos iniciales.
-- Patrón de tabla única para los clientes (tabla "cliente") y para las
-- membresías (tabla "membresia"): el tipo se indica con una columna.
-- Ejecuta el script completo (en MySQL Workbench: icono del rayo).
-- OJO: borra y vuelve a crear la base "gimnasio".
-- =====================================================================

DROP DATABASE IF EXISTS gimnasio;
CREATE DATABASE gimnasio CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE gimnasio;

-- Catálogo de objetivos
CREATE TABLE objetivo (
    id_objetivo  INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_objetivo PRIMARY KEY (id_objetivo),
    CONSTRAINT uq_objetivo_descripcion UNIQUE (descripcion)
);

-- Catálogo de tipos de membresía
CREATE TABLE tipo_membresia (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_membresia PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_membresia_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados de membresía (el id marca el orden: 1 -> 2 -> 3)
CREATE TABLE estado_membresia (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_membresia PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_membresia_descripcion UNIQUE (descripcion)
);

-- Clientes del gimnasio.
-- calorias_min y calorias_max son las calorías diarias que el cliente necesita
-- consumir; la aplicación las calcula y las guarda al registrar al cliente.
CREATE TABLE cliente (
    id                  INT           NOT NULL AUTO_INCREMENT,
    id_objetivo         INT           NOT NULL,
    nombre              VARCHAR(80)   NOT NULL,
    edad                INT           NOT NULL,
    sexo                VARCHAR(10)   NOT NULL,
    altura_cm           DECIMAL(5,1)  NOT NULL,
    peso_kg             DECIMAL(5,1)  NOT NULL,
    dias_entrenamiento  INT           NOT NULL,
    calorias_min        INT           NOT NULL,
    calorias_max        INT           NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT fk_cliente_objetivo FOREIGN KEY (id_objetivo) REFERENCES objetivo (id_objetivo),
    CONSTRAINT ck_cliente_edad CHECK (edad BETWEEN 14 AND 90),
    CONSTRAINT ck_cliente_sexo CHECK (sexo IN ('Masculino', 'Femenino')),
    CONSTRAINT ck_cliente_altura CHECK (altura_cm BETWEEN 100 AND 250),
    CONSTRAINT ck_cliente_peso CHECK (peso_kg BETWEEN 30 AND 300),
    CONSTRAINT ck_cliente_dias CHECK (dias_entrenamiento BETWEEN 1 AND 7)
);

-- Membresías de los clientes. Un cliente puede tener varias.
-- Al eliminar un cliente se eliminan también sus membresías.
CREATE TABLE membresia (
    id             INT   NOT NULL AUTO_INCREMENT,
    id_cliente     INT   NOT NULL,
    id_tipo        INT   NOT NULL,
    id_estado      INT   NOT NULL,
    fecha_inicio   DATE  NOT NULL,
    fecha_termino  DATE  NOT NULL,
    valor          INT   NOT NULL,
    CONSTRAINT pk_membresia PRIMARY KEY (id),
    CONSTRAINT fk_membresia_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id) ON DELETE CASCADE,
    CONSTRAINT fk_membresia_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_membresia (id_tipo),
    CONSTRAINT fk_membresia_estado FOREIGN KEY (id_estado) REFERENCES estado_membresia (id_estado),
    CONSTRAINT ck_membresia_fechas CHECK (fecha_termino > fecha_inicio),
    CONSTRAINT ck_membresia_valor CHECK (valor > 0)
);

-- Datos iniciales
INSERT INTO objetivo (id_objetivo, descripcion) VALUES (1, 'Definición');
INSERT INTO objetivo (id_objetivo, descripcion) VALUES (2, 'Mantención');
INSERT INTO objetivo (id_objetivo, descripcion) VALUES (3, 'Volumen');

INSERT INTO tipo_membresia (id_tipo, descripcion) VALUES (1, 'Básica');    -- hasta 3 días por semana
INSERT INTO tipo_membresia (id_tipo, descripcion) VALUES (2, 'Premium');   -- 7 días por semana

INSERT INTO estado_membresia (id_estado, descripcion) VALUES (1, 'Pendiente');
INSERT INTO estado_membresia (id_estado, descripcion) VALUES (2, 'Activa');
INSERT INTO estado_membresia (id_estado, descripcion) VALUES (3, 'Vencida');

-- Clientes de ejemplo (opcional: puedes borrar estas líneas y las de membresías)
INSERT INTO cliente (id_objetivo, nombre, edad, sexo, altura_cm, peso_kg, dias_entrenamiento, calorias_min, calorias_max)
VALUES (1, 'Camila Rojas', 27, 'Femenino', 165.0, 68.0, 4, 1750, 1850);
INSERT INTO cliente (id_objetivo, nombre, edad, sexo, altura_cm, peso_kg, dias_entrenamiento, calorias_min, calorias_max)
VALUES (2, 'Andrés Soto', 35, 'Masculino', 178.0, 79.5, 3, 2700, 2700);
INSERT INTO cliente (id_objetivo, nombre, edad, sexo, altura_cm, peso_kg, dias_entrenamiento, calorias_min, calorias_max)
VALUES (3, 'Matías Pérez', 22, 'Masculino', 182.0, 72.0, 5, 3000, 3100);

-- Membresías de ejemplo (valor: Básica $25.000, Premium $40.000 al mes)
INSERT INTO membresia (id_cliente, id_tipo, id_estado, fecha_inicio, fecha_termino, valor)
VALUES (1, 2, 2, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 40000);
INSERT INTO membresia (id_cliente, id_tipo, id_estado, fecha_inicio, fecha_termino, valor)
VALUES (2, 1, 2, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 25000);
INSERT INTO membresia (id_cliente, id_tipo, id_estado, fecha_inicio, fecha_termino, valor)
VALUES (3, 2, 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 40000);
