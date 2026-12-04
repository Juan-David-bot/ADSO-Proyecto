
-- =====================================================
-- PETZONE
-- MIGRACION 002 - ROLES Y PERMISOS RBAC
-- =====================================================

USE petzone;

-- =====================================================
-- 1. AGREGAR LOS NUEVOS ROLES
-- =====================================================

INSERT INTO roles (nombre, descripcion, estado) VALUES
(
    'superadministrador',
    'Administracion tecnica y seguridad del sistema',
    'activo'
),
(
    'recursos_humanos',
    'Gestion de empleados y talento humano',
    'activo'
),
(
    'sistemas',
    'Soporte tecnico y mantenimiento del sistema',
    'inactivo'
),
(
    'marketing',
    'Gestion de publicidad y contenido comercial',
    'inactivo'
),
(
    'compras',
    'Gestion de compras y proveedores',
    'inactivo'
),
(
    'logistica',
    'Gestion de despachos y entregas',
    'inactivo'
),
(
    'contabilidad',
    'Gestion financiera y contable',
    'inactivo'
),
(
    'cajero',
    'Gestion de caja y cobros',
    'inactivo'
),
(
    'recepcionista',
    'Atencion al cliente y agendamiento de citas',
    'activo'
);

-- =====================================================
-- 2. TABLA DE PERMISOS
-- =====================================================

CREATE TABLE permisos (
    id_permiso INT AUTO_INCREMENT PRIMARY KEY,

    codigo VARCHAR(100) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500),
    modulo VARCHAR(60) NOT NULL,

    estado ENUM('activo', 'inactivo')
        NOT NULL DEFAULT 'activo',

    fecha_registro TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP

) ENGINE=InnoDB;

-- =====================================================
-- 3. RELACION USUARIOS Y ROLES
-- =====================================================

CREATE TABLE usuarios_roles (
    id_usuario INT NOT NULL,
    id_rol INT NOT NULL,
    asignado_por INT,

    fecha_asignacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id_usuario, id_rol),

    CONSTRAINT fk_ur_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    CONSTRAINT fk_ur_rol
        FOREIGN KEY (id_rol)
        REFERENCES roles(id_rol),

    CONSTRAINT fk_ur_responsable
        FOREIGN KEY (asignado_por)
        REFERENCES usuarios(id_usuario)

) ENGINE=InnoDB;

-- =====================================================
-- 4. RELACION ROLES Y PERMISOS
-- =====================================================

CREATE TABLE roles_permisos (
    id_rol INT NOT NULL,
    id_permiso INT NOT NULL,
    asignado_por INT,

    fecha_asignacion TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id_rol, id_permiso),

    CONSTRAINT fk_rp_rol
        FOREIGN KEY (id_rol)
        REFERENCES roles(id_rol),

    CONSTRAINT fk_rp_permiso
        FOREIGN KEY (id_permiso)
        REFERENCES permisos(id_permiso),

    CONSTRAINT fk_rp_responsable
        FOREIGN KEY (asignado_por)
        REFERENCES usuarios(id_usuario)

) ENGINE=InnoDB;

-- =====================================================
-- 5. MIGRAR LOS ROLES EXISTENTES
-- =====================================================

INSERT INTO usuarios_roles (
    id_usuario,
    id_rol
)
SELECT
    id_usuario,
    id_rol
FROM usuarios;

-- =====================================================
-- 6. PERMISOS DEL SISTEMA
-- =====================================================

INSERT INTO permisos (
    codigo,
    nombre,
    modulo
) VALUES

-- DASHBOARD

('dashboard.ver', 'Consultar dashboard', 'dashboard'),

-- SEGURIDAD

('roles.ver', 'Consultar roles', 'seguridad'),
('roles.gestionar', 'Gestionar roles', 'seguridad'),
('permisos.ver', 'Consultar permisos', 'seguridad'),
('permisos.gestionar', 'Gestionar permisos', 'seguridad'),
('usuarios.asignar_roles', 'Asignar roles operativos', 'seguridad'),
('usuarios.asignar_privilegiados', 'Asignar roles privilegiados', 'seguridad'),
('sesiones.gestionar', 'Gestionar sesiones', 'seguridad'),
('auditoria.ver', 'Consultar auditorias', 'seguridad'),

-- CLIENTES

('clientes.ver', 'Consultar clientes', 'clientes'),
('clientes.crear', 'Registrar clientes', 'clientes'),
('clientes.editar', 'Actualizar clientes', 'clientes'),
('clientes.estado', 'Cambiar estado de clientes', 'clientes'),

-- EMPLEADOS

('empleados.ver', 'Consultar empleados', 'empleados'),
('empleados.crear', 'Registrar empleados', 'empleados'),
('empleados.editar', 'Actualizar empleados', 'empleados'),
('empleados.estado', 'Cambiar estado de empleados', 'empleados'),

-- CATEGORIAS

('categorias.ver', 'Consultar categorias', 'categorias'),
('categorias.crear', 'Crear categorias', 'categorias'),
('categorias.editar', 'Actualizar categorias', 'categorias'),
('categorias.estado', 'Cambiar estado de categorias', 'categorias'),

-- PRODUCTOS

('productos.ver', 'Consultar productos', 'productos'),
('productos.crear', 'Registrar productos', 'productos'),
('productos.editar', 'Actualizar productos', 'productos'),
('productos.estado', 'Cambiar estado de productos', 'productos'),
('productos.imagenes', 'Gestionar imagenes', 'productos'),
('productos.precios', 'Gestionar precios', 'productos'),
('productos.costos', 'Consultar y gestionar costos', 'productos'),

-- INVENTARIO

('inventario.ver', 'Consultar inventario', 'inventario'),
('inventario.entrada', 'Registrar entradas', 'inventario'),
('inventario.salida', 'Registrar salidas', 'inventario'),

-- PEDIDOS

('pedidos.ver', 'Consultar pedidos', 'pedidos'),
('pedidos.crear', 'Registrar pedidos', 'pedidos'),
('pedidos.editar', 'Actualizar pedidos', 'pedidos'),
('pedidos.estado', 'Cambiar estado de pedidos', 'pedidos'),
('pedidos.cancelar', 'Cancelar pedidos', 'pedidos'),

-- PAGOS

('pagos.ver', 'Consultar pagos', 'pagos'),
('pagos.registrar', 'Registrar pagos', 'pagos'),
('pagos.confirmar_presencial', 'Confirmar pagos presenciales', 'pagos'),
('pagos.reembolsar', 'Gestionar solicitudes de reembolso', 'pagos'),

-- VETERINARIA

('citas.ver', 'Consultar citas', 'veterinaria'),
('citas.crear', 'Agendar citas', 'veterinaria'),
('citas.editar', 'Reprogramar citas', 'veterinaria'),
('citas.cancelar', 'Cancelar citas', 'veterinaria'),
('citas.asignar', 'Asignar veterinarios', 'veterinaria'),

-- MASCOTAS

('mascotas.ver', 'Consultar mascotas', 'mascotas'),
('mascotas.crear', 'Registrar mascotas', 'mascotas'),
('mascotas.editar', 'Actualizar mascotas', 'mascotas'),

-- HISTORIAL CLINICO

('historial_clinico.ver', 'Consultar historial clinico autorizado', 'historial_clinico'),
('historial_clinico.crear', 'Registrar atencion clinica', 'historial_clinico'),

-- ADOPCIONES

('adopciones.ver', 'Consultar adopciones', 'adopciones'),
('adopciones.crear', 'Registrar animales para adopcion', 'adopciones'),
('adopciones.editar', 'Actualizar publicaciones de adopcion', 'adopciones'),
('adopciones.evaluar', 'Evaluar solicitudes', 'adopciones'),
('adopciones.aprobar', 'Aprobar solicitudes', 'adopciones'),
('adopciones.finalizar', 'Finalizar adopciones', 'adopciones'),

-- REPORTES

('reportes.ver', 'Consultar reportes', 'reportes'),
('reportes.exportar', 'Exportar reportes', 'reportes'),

-- CONFIGURACION

('configuracion.ver', 'Consultar configuracion', 'configuracion'),
('configuracion.editar', 'Actualizar configuracion', 'configuracion'),

-- FUNCIONALIDADES PERSONALES DEL CLIENTE

('perfil.ver', 'Consultar perfil propio', 'cliente'),
('perfil.editar', 'Actualizar perfil propio', 'cliente'),
('direcciones.gestionar', 'Gestionar direcciones propias', 'cliente'),
('carrito.gestionar', 'Gestionar carrito propio', 'cliente'),
('favoritos.gestionar', 'Gestionar favoritos propios', 'cliente'),
('compras.realizar', 'Realizar compras propias', 'cliente'),
('compras.ver', 'Consultar compras propias', 'cliente'),
('mascotas.propias', 'Gestionar mascotas propias', 'cliente'),
('citas.propias', 'Gestionar citas propias', 'cliente'),
('historial_clinico.propio', 'Consultar historial de mascotas autorizadas', 'cliente'),
('adopciones.solicitar', 'Solicitar adopciones', 'cliente'),
('adopciones.propias', 'Consultar solicitudes propias', 'cliente'),

-- FUTUROS MODULOS

('marketing.gestionar', 'Gestionar contenido publicitario', 'marketing'),
('proveedores.gestionar', 'Gestionar proveedores', 'compras'),
('compras_empresa.gestionar', 'Gestionar compras empresariales', 'compras'),
('logistica.gestionar', 'Gestionar despachos', 'logistica'),
('contabilidad.gestionar', 'Gestionar contabilidad', 'contabilidad'),
('caja.gestionar', 'Gestionar operaciones de caja', 'caja'),
('sistemas.monitorear', 'Monitorear el sistema', 'sistemas'),
('sistemas.soporte', 'Gestionar soporte tecnico', 'sistemas');

-- =====================================================
-- 7. DESACTIVAR PERMISOS DE FUNCIONALIDADES FUTURAS
-- =====================================================

UPDATE permisos
SET estado = 'inactivo'
WHERE modulo IN (
    'marketing',
    'compras',
    'logistica',
    'contabilidad',
    'caja',
    'sistemas'
)
OR codigo IN (
    'auditoria.ver',
    'sesiones.gestionar',
    'roles.gestionar',
    'permisos.gestionar'
);

-- =====================================================
-- 8. PERMISOS DEL SUPERADMINISTRADOR
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'superadministrador'
AND p.modulo NOT IN (
    'historial_clinico',
    'cliente'
)
AND p.estado = 'activo';

-- =====================================================
-- 9. PERMISOS DEL ADMINISTRADOR
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'administrador'
AND p.estado = 'activo'
AND (
    p.modulo IN (
        'dashboard',
        'clientes',
        'empleados',
        'categorias',
        'productos',
        'inventario',
        'pedidos',
        'pagos',
        'veterinaria',
        'mascotas',
        'adopciones',
        'reportes',
        'configuracion'
    )
    OR p.codigo IN (
        'roles.ver',
        'usuarios.asignar_roles'
    )
);

-- =====================================================
-- 10. PERMISOS DE RECURSOS HUMANOS
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'recursos_humanos'
AND p.codigo IN (
    'dashboard.ver',
    'empleados.ver',
    'empleados.crear',
    'empleados.editar',
    'empleados.estado',
    'roles.ver'
);

-- =====================================================
-- 11. PERMISOS DEL VENDEDOR
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'vendedor'
AND p.codigo IN (
    'dashboard.ver',
    'clientes.ver',
    'clientes.crear',
    'clientes.editar',
    'productos.ver',
    'inventario.ver',
    'pedidos.ver',
    'pedidos.crear',
    'pedidos.editar',
    'pedidos.estado',
    'pedidos.cancelar',
    'pagos.ver',
    'pagos.registrar',
    'pagos.confirmar_presencial'
);

-- =====================================================
-- 12. PERMISOS DE INVENTARIO
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'inventario'
AND p.modulo IN (
    'dashboard',
    'categorias',
    'productos',
    'inventario'
)
AND p.estado = 'activo';

-- =====================================================
-- 13. PERMISOS DEL VETERINARIO
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'veterinario'
AND p.codigo IN (
    'dashboard.ver',
    'citas.ver',
    'mascotas.ver',
    'historial_clinico.ver',
    'historial_clinico.crear'
);

-- =====================================================
-- 14. PERMISOS DEL RECEPCIONISTA
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'recepcionista'
AND p.codigo IN (
    'dashboard.ver',
    'clientes.ver',
    'clientes.crear',
    'clientes.editar',
    'mascotas.ver',
    'mascotas.crear',
    'mascotas.editar',
    'citas.ver',
    'citas.crear',
    'citas.editar',
    'citas.cancelar',
    'citas.asignar'
);

-- =====================================================
-- 15. PERMISOS DE ADOPCIONES
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'adopciones'
AND p.codigo IN (
    'dashboard.ver',
    'clientes.ver',
    'mascotas.ver',
    'adopciones.ver',
    'adopciones.crear',
    'adopciones.editar',
    'adopciones.evaluar',
    'adopciones.aprobar',
    'adopciones.finalizar'
);

-- =====================================================
-- 16. PERMISOS DEL CLIENTE
-- =====================================================

INSERT INTO roles_permisos (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre = 'cliente'
AND p.modulo = 'cliente'
AND p.estado = 'activo';

-- =====================================================
-- 17. VERIFICAR LA MIGRACION
-- =====================================================

SELECT
    u.id_usuario,
    u.correo,
    u.id_rol AS rol_anterior
FROM usuarios u
LEFT JOIN usuarios_roles ur
    ON ur.id_usuario = u.id_usuario
    AND ur.id_rol = u.id_rol
WHERE ur.id_usuario IS NULL;

-- La consulta anterior debe devolver cero filas.

SELECT COUNT(*) AS total_tablas
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'petzone'
AND TABLE_TYPE = 'BASE TABLE';

SELECT COUNT(*) AS total_roles
FROM roles;

SELECT COUNT(*) AS total_permisos
FROM permisos;

SELECT
    r.nombre AS rol,
    r.estado,
    COUNT(rp.id_permiso) AS permisos_asignados
FROM roles r
LEFT JOIN roles_permisos rp
    ON r.id_rol = rp.id_rol
GROUP BY r.id_rol, r.nombre, r.estado
ORDER BY r.id_rol;

-- =====================================================
-- FIN DE LA MIGRACION INICIAL
-- =====================================================
