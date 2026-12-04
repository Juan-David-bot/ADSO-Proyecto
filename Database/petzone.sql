
-- =====================================================
-- PROYECTO: PETZONE
-- Base de datos: petzone
-- Motor: MySQL
-- Codificación: UTF8MB4
-- =====================================================

CREATE DATABASE IF NOT EXISTS petzone
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE petzone;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 1. ROLES
-- =====================================================

CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo'
) ENGINE=InnoDB;

-- =====================================================
-- 2. USUARIOS
-- =====================================================

CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    id_rol INT NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    correo_verificado BOOLEAN NOT NULL DEFAULT FALSE,
    intentos_fallidos INT NOT NULL DEFAULT 0,
    bloqueado_hasta DATETIME,
    ultimo_acceso DATETIME,
    version_sesion INT NOT NULL DEFAULT 0,

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_usuario_intentos
        CHECK (intentos_fallidos >= 0),

    CONSTRAINT chk_usuario_version
        CHECK (version_sesion >= 0),

    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol)
        REFERENCES roles(id_rol)
) ENGINE=InnoDB;

-- =====================================================
-- 3. CLIENTES
-- =====================================================

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    tipo_documento ENUM('CC', 'CE', 'TI', 'PAS'),
    numero_documento VARCHAR(25),
    fecha_nacimiento DATE,
    ciudad VARCHAR(80),

    UNIQUE KEY uk_cliente_documento (
        tipo_documento,
        numero_documento
    ),

    CONSTRAINT fk_cliente_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 4. EMPLEADOS
-- =====================================================

CREATE TABLE empleados (
    id_empleado INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL UNIQUE,
    tipo_documento ENUM('CC', 'CE', 'PAS') NOT NULL,
    numero_documento VARCHAR(25) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    tarjeta_profesional VARCHAR(50) UNIQUE,
    especialidad VARCHAR(120),
    fecha_contratacion DATE,

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uk_empleado_documento (
        tipo_documento,
        numero_documento
    ),

    CONSTRAINT fk_empleado_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 5. DIRECCIONES
-- =====================================================

CREATE TABLE direcciones (
    id_direccion INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    alias VARCHAR(50) NOT NULL,
    destinatario VARCHAR(160) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    departamento VARCHAR(80) NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    barrio VARCHAR(100),
    direccion VARCHAR(200) NOT NULL,
    complemento VARCHAR(200),
    principal BOOLEAN NOT NULL DEFAULT FALSE,

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    direccion_principal INT GENERATED ALWAYS AS (
        CASE
            WHEN principal = TRUE AND estado = 'activo'
            THEN id_cliente
            ELSE NULL
        END
    ) STORED,

    UNIQUE KEY uk_direccion_principal (
        direccion_principal
    ),

    UNIQUE KEY uk_direccion_propietario (
        id_direccion,
        id_cliente
    ),

    CONSTRAINT fk_direccion_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB;

-- =====================================================
-- 6. CATEGORIAS
-- =====================================================

CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(500) NOT NULL,
    imagen VARCHAR(500),

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- 7. PRODUCTOS
-- =====================================================

CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    marca VARCHAR(80) NOT NULL,

    especie ENUM('Perro', 'Gato', 'Otros', 'Todas')
        NOT NULL,

    descripcion VARCHAR(1000) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    costo DECIMAL(12,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    imagen VARCHAR(500),

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_producto_precio CHECK (precio > 0),
    CONSTRAINT chk_producto_costo CHECK (costo >= 0),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_minimo CHECK (stock_minimo >= 0),

    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria),

    INDEX idx_producto_nombre (nombre),
    INDEX idx_producto_estado (estado)
) ENGINE=InnoDB;

-- =====================================================
-- 8. CARRITOS
-- =====================================================

CREATE TABLE carritos (
    id_carrito INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL UNIQUE,

    fecha_creacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_carrito_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB;

-- =====================================================
-- 9. DETALLE DEL CARRITO
-- =====================================================

CREATE TABLE detalle_carrito (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_carrito INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,

    UNIQUE KEY uk_carrito_producto (
        id_carrito,
        id_producto
    ),

    CONSTRAINT chk_carrito_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT fk_detalle_carrito
        FOREIGN KEY (id_carrito)
        REFERENCES carritos(id_carrito)
        ON DELETE CASCADE,

    CONSTRAINT fk_carrito_producto
        FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
) ENGINE=InnoDB;

-- =====================================================
-- 10. FAVORITOS
-- =====================================================

CREATE TABLE favoritos (
    id_cliente INT NOT NULL,
    id_producto INT NOT NULL,

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id_cliente, id_producto),

    CONSTRAINT fk_favorito_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente),

    CONSTRAINT fk_favorito_producto
        FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
) ENGINE=InnoDB;

-- =====================================================
-- 11. PEDIDOS
-- =====================================================

CREATE TABLE pedidos (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_direccion INT,
    id_empleado INT,
    codigo VARCHAR(40) NOT NULL UNIQUE,

    destinatario VARCHAR(160) NOT NULL,
    telefono_entrega VARCHAR(20) NOT NULL,
    direccion_entrega VARCHAR(500) NOT NULL,

    subtotal DECIMAL(12,2) NOT NULL,
    costo_envio DECIMAL(12,2) NOT NULL DEFAULT 0,

    total DECIMAL(12,2)
        GENERATED ALWAYS AS (
            subtotal + costo_envio
        ) STORED,

    estado ENUM(
        'Pendiente',
        'Confirmado',
        'En preparación',
        'Enviado',
        'Entregado',
        'Cancelado'
    ) NOT NULL DEFAULT 'Pendiente',

    stock_descontado BOOLEAN NOT NULL DEFAULT FALSE,
    observaciones VARCHAR(500),

    fecha_pedido TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_pedido_subtotal CHECK (subtotal >= 0),
    CONSTRAINT chk_pedido_envio CHECK (costo_envio >= 0),

    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente),

    CONSTRAINT fk_pedido_direccion
        FOREIGN KEY (id_direccion, id_cliente)
        REFERENCES direcciones(id_direccion, id_cliente),

    CONSTRAINT fk_pedido_empleado
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado),

    INDEX idx_pedido_estado_fecha (
        estado,
        fecha_pedido
    )
) ENGINE=InnoDB;

-- =====================================================
-- 12. DETALLE DEL PEDIDO
-- =====================================================

CREATE TABLE detalle_pedido (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,

    codigo_producto VARCHAR(30) NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,

    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,

    subtotal DECIMAL(12,2)
        GENERATED ALWAYS AS (
            cantidad * precio_unitario
        ) STORED,

    UNIQUE KEY uk_pedido_producto (
        id_pedido,
        id_producto
    ),

    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0),

    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido),

    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto)
) ENGINE=InnoDB;

-- =====================================================
-- 13. HISTORIAL DE PEDIDOS
-- =====================================================

CREATE TABLE historial_pedidos (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_usuario INT,

    estado_anterior VARCHAR(40),
    estado_nuevo VARCHAR(40) NOT NULL,
    observaciones VARCHAR(500),

    fecha TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_historial_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido),

    CONSTRAINT fk_historial_pedido_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 14. MOVIMIENTOS DE INVENTARIO
-- =====================================================

CREATE TABLE movimientos_inventario (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    id_empleado INT NOT NULL,
    id_pedido INT,

    codigo VARCHAR(40) NOT NULL UNIQUE,
    tipo ENUM('Entrada', 'Salida') NOT NULL,
    cantidad INT NOT NULL,
    motivo VARCHAR(100) NOT NULL,
    observaciones VARCHAR(500),

    stock_anterior INT NOT NULL,
    stock_nuevo INT NOT NULL,

    fecha TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_movimiento_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_movimiento_stock
        CHECK (
            stock_anterior >= 0
            AND stock_nuevo >= 0
        ),

    CONSTRAINT chk_movimiento_resultado
        CHECK (
            (tipo = 'Entrada'
                AND stock_nuevo = stock_anterior + cantidad)
            OR
            (tipo = 'Salida'
                AND stock_nuevo = stock_anterior - cantidad)
        ),

    UNIQUE KEY uk_movimiento_pedido (
        id_pedido,
        id_producto,
        tipo
    ),

    CONSTRAINT fk_movimiento_producto
        FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    CONSTRAINT fk_movimiento_empleado
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado),

    CONSTRAINT fk_movimiento_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido),

    INDEX idx_movimientos_fecha (fecha)
) ENGINE=InnoDB;

-- =====================================================
-- 15. MASCOTAS
-- =====================================================

CREATE TABLE mascotas (
    id_mascota INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT,

    nombre VARCHAR(80) NOT NULL,
    especie ENUM('Perro', 'Gato', 'Otro') NOT NULL,
    raza VARCHAR(80),
    sexo ENUM('Macho', 'Hembra') NOT NULL,
    fecha_nacimiento DATE,
    color VARCHAR(80),
    peso DECIMAL(6,2),
    esterilizado BOOLEAN NOT NULL DEFAULT FALSE,
    imagen VARCHAR(500),
    observaciones VARCHAR(1000),

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_mascota_peso
        CHECK (peso > 0),

    CONSTRAINT fk_mascota_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB;

-- =====================================================
-- 16. HISTORIAL DE PROPIETARIOS
-- =====================================================

CREATE TABLE historial_propietarios (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_mascota INT NOT NULL,
    id_cliente INT NOT NULL,

    fecha_inicio DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_fin DATETIME,
    motivo VARCHAR(200),

    propietario_vigente INT GENERATED ALWAYS AS (
        CASE
            WHEN fecha_fin IS NULL
            THEN id_mascota
            ELSE NULL
        END
    ) STORED,

    UNIQUE KEY uk_propietario_vigente (
        propietario_vigente
    ),

    CONSTRAINT chk_propietario_fechas
        CHECK (
            fecha_fin IS NULL
            OR fecha_fin >= fecha_inicio
        ),

    CONSTRAINT fk_propietario_mascota
        FOREIGN KEY (id_mascota)
        REFERENCES mascotas(id_mascota),

    CONSTRAINT fk_propietario_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB;

-- =====================================================
-- 17. SERVICIOS VETERINARIOS
-- =====================================================

CREATE TABLE servicios_veterinarios (
    id_servicio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL UNIQUE,
    descripcion VARCHAR(1000),

    modalidad ENUM('Presencial', 'Telefonica')
        NOT NULL,

    precio DECIMAL(12,2) NOT NULL DEFAULT 0,
    duracion_minutos INT NOT NULL,

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    CONSTRAINT chk_servicio_precio CHECK (precio >= 0),

    CONSTRAINT chk_servicio_duracion
        CHECK (duracion_minutos > 0)
) ENGINE=InnoDB;

-- =====================================================
-- 18. CITAS VETERINARIAS
-- =====================================================

CREATE TABLE citas_veterinarias (
    id_cita INT AUTO_INCREMENT PRIMARY KEY,
    id_mascota INT NOT NULL,
    id_cliente INT,
    id_empleado INT,
    id_servicio INT NOT NULL,

    codigo VARCHAR(40) NOT NULL UNIQUE,
    fecha_cita DATE NOT NULL,
    hora_cita TIME NOT NULL,
    duracion_minutos INT NOT NULL,
    precio_servicio DECIMAL(12,2) NOT NULL,

    telefono_contacto VARCHAR(20),
    motivo VARCHAR(1000) NOT NULL,

    estado ENUM(
        'Pendiente',
        'Confirmada',
        'Realizada',
        'Cancelada'
    ) NOT NULL DEFAULT 'Pendiente',

    enviar_correo BOOLEAN NOT NULL DEFAULT TRUE,
    correo_notificacion VARCHAR(150),
    enviar_whatsapp BOOLEAN NOT NULL DEFAULT FALSE,
    whatsapp_notificacion VARCHAR(20),

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_cita_precio
        CHECK (precio_servicio >= 0),

    CONSTRAINT chk_cita_duracion
        CHECK (duracion_minutos > 0),

    CONSTRAINT chk_cita_hora
        CHECK (
            hora_cita >= '00:00:00'
            AND hora_cita <= '23:59:59'
        ),

    CONSTRAINT chk_cita_veterinario
        CHECK (
            estado NOT IN ('Confirmada', 'Realizada')
            OR id_empleado IS NOT NULL
        ),

    CONSTRAINT fk_cita_mascota
        FOREIGN KEY (id_mascota)
        REFERENCES mascotas(id_mascota),

    CONSTRAINT fk_cita_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente),

    CONSTRAINT fk_cita_veterinario
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado),

    CONSTRAINT fk_cita_servicio
        FOREIGN KEY (id_servicio)
        REFERENCES servicios_veterinarios(id_servicio),

    INDEX idx_agenda_veterinario (
        id_empleado,
        fecha_cita,
        hora_cita
    )
) ENGINE=InnoDB;

-- =====================================================
-- 19. HISTORIAL DE CITAS
-- =====================================================

CREATE TABLE historial_citas (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_cita INT NOT NULL,
    id_usuario INT,

    estado_anterior VARCHAR(40),
    estado_nuevo VARCHAR(40) NOT NULL,
    observaciones VARCHAR(500),

    fecha TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_historial_cita
        FOREIGN KEY (id_cita)
        REFERENCES citas_veterinarias(id_cita),

    CONSTRAINT fk_historial_cita_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 20. HISTORIAL CLINICO
-- =====================================================

CREATE TABLE historial_clinico (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_cita INT NOT NULL UNIQUE,
    id_empleado INT NOT NULL,

    peso DECIMAL(6,2) NOT NULL,
    valoracion TEXT NOT NULL,
    diagnostico TEXT NOT NULL,
    tratamiento TEXT NOT NULL,
    recomendaciones TEXT NOT NULL,
    proximo_control DATE,

    fecha_atencion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_historial_peso
        CHECK (peso > 0),

    CONSTRAINT fk_clinico_cita
        FOREIGN KEY (id_cita)
        REFERENCES citas_veterinarias(id_cita),

    CONSTRAINT fk_clinico_empleado
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado)
) ENGINE=InnoDB;

-- =====================================================
-- 21. PAGOS
-- Pagos comerciales y veterinarios
-- =====================================================

CREATE TABLE pagos (
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT,
    id_cita INT,
    id_empleado INT,

    codigo VARCHAR(40) NOT NULL UNIQUE,

    metodo ENUM('PSE', 'Presencial') NOT NULL,
    monto DECIMAL(12,2) NOT NULL,

    estado ENUM(
        'Pendiente',
        'Aprobado',
        'Rechazado',
        'Reembolso pendiente',
        'Reembolsado',
        'Anulado'
    ) NOT NULL DEFAULT 'Pendiente',

    referencia VARCHAR(150),
    proveedor_pago VARCHAR(80),

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_pago DATETIME,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    pedido_pagado INT GENERATED ALWAYS AS (
        CASE
            WHEN estado IN ('Aprobado', 'Reembolso pendiente')
            THEN id_pedido
            ELSE NULL
        END
    ) STORED,

    cita_pagada INT GENERATED ALWAYS AS (
        CASE
            WHEN estado IN ('Aprobado', 'Reembolso pendiente')
            THEN id_cita
            ELSE NULL
        END
    ) STORED,

    UNIQUE KEY uk_pago_pedido_aprobado (pedido_pagado),
    UNIQUE KEY uk_pago_cita_aprobada (cita_pagada),

    UNIQUE KEY uk_pago_referencia (
        proveedor_pago,
        referencia
    ),

    CONSTRAINT chk_pago_monto
        CHECK (monto > 0),

    CONSTRAINT chk_pago_origen
        CHECK (
            (id_pedido IS NOT NULL AND id_cita IS NULL)
            OR
            (id_pedido IS NULL AND id_cita IS NOT NULL)
        ),

    CONSTRAINT chk_pago_aprobacion
        CHECK (
            estado NOT IN (
                'Aprobado',
                'Reembolso pendiente',
                'Reembolsado'
            )
            OR fecha_pago IS NOT NULL
        ),

    CONSTRAINT chk_pago_pse
        CHECK (
            metodo <> 'PSE'
            OR estado NOT IN (
                'Aprobado',
                'Reembolso pendiente',
                'Reembolsado'
            )
            OR (
                referencia IS NOT NULL
                AND proveedor_pago IS NOT NULL
            )
        ),

    CONSTRAINT fk_pago_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido),

    CONSTRAINT fk_pago_cita
        FOREIGN KEY (id_cita)
        REFERENCES citas_veterinarias(id_cita),

    CONSTRAINT fk_pago_empleado
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado),

    INDEX idx_pago_estado (estado)
) ENGINE=InnoDB;

-- =====================================================
-- 22. HISTORIAL DE PAGOS
-- =====================================================

CREATE TABLE historial_pagos (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_pago INT NOT NULL,
    id_usuario INT,

    estado_anterior VARCHAR(40),
    estado_nuevo VARCHAR(40) NOT NULL,
    referencia VARCHAR(150),
    observaciones VARCHAR(500),

    fecha TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_historial_pago
        FOREIGN KEY (id_pago)
        REFERENCES pagos(id_pago),

    CONSTRAINT fk_historial_pago_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 23. MASCOTAS EN ADOPCION
-- =====================================================

CREATE TABLE mascotas_adopcion (
    id_adopcion INT AUTO_INCREMENT PRIMARY KEY,
    id_mascota INT NOT NULL UNIQUE,

    tamano ENUM('Pequeño', 'Mediano', 'Grande')
        NOT NULL,

    personalidad VARCHAR(500),
    descripcion TEXT NOT NULL,
    historia TEXT,

    vacunado BOOLEAN NOT NULL DEFAULT FALSE,
    desparasitado BOOLEAN NOT NULL DEFAULT FALSE,

    compatible_ninos BOOLEAN,
    compatible_perros BOOLEAN,
    compatible_gatos BOOLEAN,

    estado ENUM(
        'Disponible',
        'En proceso de adopción',
        'Adoptada',
        'No disponible'
    ) NOT NULL DEFAULT 'Disponible',

    fecha_publicacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_adopcion_mascota
        FOREIGN KEY (id_mascota)
        REFERENCES mascotas(id_mascota)
) ENGINE=InnoDB;

-- =====================================================
-- 24. SOLICITUDES DE ADOPCION
-- =====================================================

CREATE TABLE solicitudes_adopcion (
    id_solicitud INT AUTO_INCREMENT PRIMARY KEY,
    id_adopcion INT NOT NULL,
    id_cliente INT NOT NULL,
    id_empleado INT,

    codigo VARCHAR(40) NOT NULL UNIQUE,

    nombre_solicitante VARCHAR(160) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    ciudad VARCHAR(80) NOT NULL,
    barrio VARCHAR(100),
    direccion VARCHAR(200) NOT NULL,

    tipo_vivienda VARCHAR(50) NOT NULL,
    condicion_vivienda VARCHAR(50) NOT NULL,
    permite_mascotas BOOLEAN NOT NULL,
    acuerdo_familia VARCHAR(30) NOT NULL,

    experiencia TEXT,
    otras_mascotas BOOLEAN NOT NULL DEFAULT FALSE,
    detalle_mascotas TEXT,
    tiempo_disponible VARCHAR(80),
    recursos VARCHAR(255),

    motivo TEXT NOT NULL,
    plan_cuidado TEXT NOT NULL,

    acepta_cuidado BOOLEAN NOT NULL,
    acepta_no_abandono BOOLEAN NOT NULL,
    acepta_seguimiento BOOLEAN NOT NULL,
    acepta_veracidad BOOLEAN NOT NULL,
    acepta_condiciones BOOLEAN NOT NULL,

    estado ENUM(
        'Pendiente',
        'En revisión',
        'Entrevista programada',
        'Aprobada',
        'Rechazada',
        'Cancelada',
        'Finalizada'
    ) NOT NULL DEFAULT 'Pendiente',

    fecha_entrevista DATETIME,
    entrevista_realizada BOOLEAN NOT NULL DEFAULT FALSE,
    observaciones TEXT,

    fecha_solicitud TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    fecha_finalizacion DATETIME,

    reserva_exclusiva INT
        GENERATED ALWAYS AS (
            CASE
                WHEN estado IN ('Aprobada', 'Finalizada')
                THEN id_adopcion
                ELSE NULL
            END
        ) STORED,

    UNIQUE KEY uk_adopcion_exclusiva (
        reserva_exclusiva
    ),

    CONSTRAINT chk_adopcion_condiciones
        CHECK (
            acepta_cuidado = TRUE
            AND acepta_no_abandono = TRUE
            AND acepta_seguimiento = TRUE
            AND acepta_veracidad = TRUE
            AND acepta_condiciones = TRUE
        ),

    CONSTRAINT chk_adopcion_entrevista
        CHECK (
            estado NOT IN (
                'Entrevista programada',
                'Aprobada',
                'Finalizada'
            )
            OR fecha_entrevista IS NOT NULL
        ),

    CONSTRAINT chk_adopcion_aprobacion
        CHECK (
            estado NOT IN ('Aprobada', 'Finalizada')
            OR entrevista_realizada = TRUE
        ),

    CONSTRAINT chk_adopcion_finalizacion
        CHECK (
            estado <> 'Finalizada'
            OR fecha_finalizacion IS NOT NULL
        ),

    CONSTRAINT fk_solicitud_adopcion
        FOREIGN KEY (id_adopcion)
        REFERENCES mascotas_adopcion(id_adopcion),

    CONSTRAINT fk_solicitud_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente),

    CONSTRAINT fk_solicitud_empleado
        FOREIGN KEY (id_empleado)
        REFERENCES empleados(id_empleado),

    INDEX idx_solicitud_empleado (
        id_empleado,
        estado
    )
) ENGINE=InnoDB;

-- =====================================================
-- 25. HISTORIAL DE ADOPCIONES
-- =====================================================

CREATE TABLE historial_adopciones (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_solicitud INT NOT NULL,
    id_usuario INT,

    estado_anterior VARCHAR(40),
    estado_nuevo VARCHAR(40) NOT NULL,
    observaciones TEXT,

    fecha TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_historial_adopcion
        FOREIGN KEY (id_solicitud)
        REFERENCES solicitudes_adopcion(id_solicitud),

    CONSTRAINT fk_historial_adopcion_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 26. CONFIGURACION GENERAL
-- =====================================================

CREATE TABLE configuracion (
    id_configuracion INT PRIMARY KEY,
    id_usuario_actualizacion INT,

    nombre VARCHAR(100) NOT NULL DEFAULT 'PetZone',
    descripcion VARCHAR(500),
    nit VARCHAR(25),
    correo VARCHAR(150),
    telefono VARCHAR(20),
    whatsapp VARCHAR(20),
    direccion VARCHAR(200),
    ciudad VARCHAR(80) NOT NULL DEFAULT 'Cali',

    moneda CHAR(3) NOT NULL DEFAULT 'COP',

    zona_horaria VARCHAR(60)
        NOT NULL DEFAULT 'America/Bogota',

    apertura TIME NOT NULL DEFAULT '08:00:00',
    cierre TIME NOT NULL DEFAULT '18:00:00',

    dias_atencion VARCHAR(150) NOT NULL
        DEFAULT 'Lunes,Martes,Miércoles,Jueves,Viernes,Sábado',

    notificaciones_correo BOOLEAN NOT NULL DEFAULT TRUE,
    notificaciones_whatsapp BOOLEAN NOT NULL DEFAULT FALSE,
    alertas_inventario BOOLEAN NOT NULL DEFAULT TRUE,
    recordatorios_citas BOOLEAN NOT NULL DEFAULT TRUE,
    horas_recordatorio INT NOT NULL DEFAULT 24,

    fecha_actualizacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_configuracion_unica
        CHECK (id_configuracion = 1),

    CONSTRAINT chk_configuracion_horario
        CHECK (apertura < cierre),

    CONSTRAINT chk_configuracion_recordatorio
        CHECK (horas_recordatorio IN (12, 24, 48)),

    CONSTRAINT fk_configuracion_usuario
        FOREIGN KEY (id_usuario_actualizacion)
        REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;

-- =====================================================
-- 27. NOTIFICACIONES
-- =====================================================

CREATE TABLE notificaciones (
    id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,

    id_pedido INT,
    id_cita INT,
    id_solicitud INT,

    titulo VARCHAR(150) NOT NULL,
    mensaje TEXT NOT NULL,

    tipo ENUM(
        'Pedido',
        'Pago',
        'Cita',
        'Adopcion',
        'Inventario',
        'Sistema'
    ) NOT NULL DEFAULT 'Sistema',

    canal ENUM(
        'Sistema',
        'Correo',
        'WhatsApp'
    ) NOT NULL DEFAULT 'Sistema',

    estado ENUM(
        'Pendiente',
        'Enviada',
        'Error'
    ) NOT NULL DEFAULT 'Pendiente',

    leida BOOLEAN NOT NULL DEFAULT FALSE,

    fecha_programada DATETIME,
    fecha_envio DATETIME,

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notificacion_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    CONSTRAINT fk_notificacion_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido),

    CONSTRAINT fk_notificacion_cita
        FOREIGN KEY (id_cita)
        REFERENCES citas_veterinarias(id_cita),

    CONSTRAINT fk_notificacion_adopcion
        FOREIGN KEY (id_solicitud)
        REFERENCES solicitudes_adopcion(id_solicitud),

    INDEX idx_notificacion_usuario (
        id_usuario,
        leida
    ),

    INDEX idx_notificacion_envio (
        estado,
        fecha_programada
    )
) ENGINE=InnoDB;

-- =====================================================
-- DATOS INICIALES
-- =====================================================

START TRANSACTION;

-- ROLES DEL SISTEMA

INSERT INTO roles (nombre, descripcion) VALUES
('administrador', 'Gestión general del sistema'),
('cliente', 'Compras, citas, mascotas y adopciones'),
('vendedor', 'Gestión comercial y pedidos'),
('inventario', 'Gestión de productos y existencias'),
('veterinario', 'Atención veterinaria e historial clínico'),
('adopciones', 'Gestión de solicitudes de adopción');

-- CATEGORIAS INICIALES

INSERT INTO categorias (nombre, descripcion) VALUES
('Alimentación', 'Alimentos y suplementos para mascotas.'),
('Accesorios', 'Collares, correas y accesorios.'),
('Higiene y cuidado', 'Productos de limpieza y bienestar animal.'),
('Juguetes', 'Productos de entretenimiento para mascotas.'),
('Camas y descanso', 'Productos para el descanso de las mascotas.');

-- SERVICIOS VETERINARIOS

INSERT INTO servicios_veterinarios (
    nombre,
    descripcion,
    modalidad,
    precio,
    duracion_minutos
) VALUES
(
    'Consulta general',
    'Valoración general de la mascota.',
    'Presencial',
    45000,
    30
),
(
    'Vacunación',
    'Servicio de vacunación veterinaria.',
    'Presencial',
    55000,
    20
),
(
    'Desparasitación',
    'Control veterinario de parásitos.',
    'Presencial',
    30000,
    20
),
(
    'Control nutricional',
    'Valoración nutricional de la mascota.',
    'Presencial',
    40000,
    30
),
(
    'Higiene dental',
    'Servicio de higiene dental veterinaria.',
    'Presencial',
    80000,
    45
),
(
    'Chequeo preventivo',
    'Revisión preventiva de la mascota.',
    'Presencial',
    60000,
    40
),
(
    'Orientación veterinaria telefónica',
    'Orientación básica por vía telefónica.',
    'Telefonica',
    0,
    30
);

-- CONFIGURACION INICIAL

INSERT INTO configuracion (
    id_configuracion,
    nombre,
    descripcion,
    ciudad
) VALUES (
    1,
    'PetZone',
    'Tienda de mascotas, servicios veterinarios y adopciones.',
    'Cali'
);

COMMIT;

-- =====================================================
-- VERIFICACION FINAL
-- =====================================================

SHOW TABLES;

SELECT COUNT(*) AS total_tablas
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'petzone'
AND TABLE_TYPE = 'BASE TABLE';

SELECT * FROM roles;

SELECT * FROM categorias;

SELECT * FROM servicios_veterinarios;

SELECT * FROM configuracion;

-- =====================================================
-- FIN DEL SCRIPT PETZONE
-- =====================================================
