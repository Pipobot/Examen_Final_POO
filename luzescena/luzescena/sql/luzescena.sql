-- LuzEscena - Script de creacion y datos ficticios (MySQL 8.0.16 o superior)
-- Modelo: tabla 'reserva' con los atributos comunes y una tabla por subtipo
-- (foco_led, proyector) que comparte la clave primaria con 'reserva'.

CREATE DATABASE IF NOT EXISTS luzescena CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE luzescena;

DROP TABLE IF EXISTS proyector;
DROP TABLE IF EXISTS foco_led;
DROP TABLE IF EXISTS reserva;
DROP TABLE IF EXISTS organizador;

CREATE TABLE organizador (
    codigo VARCHAR(8)   NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT pk_organizador PRIMARY KEY (codigo),
    CONSTRAINT ck_organizador_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
);

CREATE TABLE reserva (
    codigo             VARCHAR(8)   NOT NULL,
    tipo               VARCHAR(10)  NOT NULL,
    descripcion        VARCHAR(200) NOT NULL,
    jornadas           INT          NOT NULL,
    estado             VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
    organizador_codigo VARCHAR(8)   NOT NULL,
    CONSTRAINT pk_reserva PRIMARY KEY (codigo),
    CONSTRAINT fk_reserva_organizador FOREIGN KEY (organizador_codigo)
        REFERENCES organizador (codigo) ON DELETE RESTRICT,
    CONSTRAINT ck_reserva_codigo   CHECK (codigo REGEXP '^LUZ-[0-9]{4}$'),
    CONSTRAINT ck_reserva_tipo     CHECK (tipo IN ('FocoLED', 'Proyector')),
    CONSTRAINT ck_reserva_jornadas CHECK (jornadas BETWEEN 1 AND 100),
    CONSTRAINT ck_reserva_estado   CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'FINALIZADA'))
);

CREATE TABLE foco_led (
    reserva_codigo VARCHAR(8)  NOT NULL,
    potencia_watts INT         NOT NULL,
    montaje        VARCHAR(10) NOT NULL,
    CONSTRAINT pk_foco_led PRIMARY KEY (reserva_codigo),
    CONSTRAINT fk_foco_led_reserva FOREIGN KEY (reserva_codigo)
        REFERENCES reserva (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_foco_potencia CHECK (potencia_watts BETWEEN 1 AND 500),
    CONSTRAINT ck_foco_montaje  CHECK (montaje IN ('BASICO', 'REFORZADO'))
);

CREATE TABLE proyector (
    reserva_codigo VARCHAR(8)  NOT NULL,
    resolucion     VARCHAR(10) NOT NULL,
    soporte        VARCHAR(10) NOT NULL,
    CONSTRAINT pk_proyector PRIMARY KEY (reserva_codigo),
    CONSTRAINT fk_proyector_reserva FOREIGN KEY (reserva_codigo)
        REFERENCES reserva (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_proyector_resolucion CHECK (resolucion IN ('HD', 'FULL_HD')),
    CONSTRAINT ck_proyector_soporte    CHECK (soporte IN ('MESA', 'TRIPODE'))
);

-- Datos ficticios de prueba
INSERT INTO organizador (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Productora Aurora', 'contacto@aurora.example.com'),
    ('ENT-0002', 'Eventos Costa Sur', 'reservas@costasur.example.com'),
    ('ENT-0003', 'Teatro Las Luces', 'info@lasluces.example.com');

INSERT INTO reserva (codigo, tipo, descripcion, jornadas, estado, organizador_codigo) VALUES
    ('LUZ-0001', 'FocoLED',   'Iluminacion de escenario principal', 2, 'PENDIENTE',  'ENT-0001'),
    ('LUZ-0002', 'Proyector', 'Proyeccion para charla de apertura', 3, 'EN_PROCESO', 'ENT-0002'),
    ('LUZ-0003', 'FocoLED',   'Focos para pasarela de moda',        1, 'FINALIZADA', 'ENT-0003'),
    ('LUZ-0004', 'Proyector', 'Mapping para obra de teatro',        5, 'PENDIENTE',  'ENT-0001');

INSERT INTO foco_led (reserva_codigo, potencia_watts, montaje) VALUES
    ('LUZ-0001', 10,  'REFORZADO'),
    ('LUZ-0003', 200, 'BASICO');

INSERT INTO proyector (reserva_codigo, resolucion, soporte) VALUES
    ('LUZ-0002', 'FULL_HD', 'TRIPODE'),
    ('LUZ-0004', 'HD',      'MESA');
