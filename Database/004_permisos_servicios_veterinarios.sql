USE petzone;

-- CREAR PERMISOS

INSERT IGNORE INTO permisos (
    codigo,
    nombre,
    modulo
)
VALUES
(
    'servicios.ver',
    'Consultar servicios veterinarios',
    'veterinaria'
),
(
    'servicios.gestionar',
    'Gestionar servicios veterinarios',
    'veterinaria'
);

-- ASIGNAR PERMISOS A SUPERADMINISTRADOR Y ADMINISTRADOR

INSERT IGNORE INTO roles_permisos (
    id_rol,
    id_permiso
)
SELECT
    r.id_rol,
    p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre IN (
    'superadministrador',
    'administrador'
)
AND p.codigo IN (
    'servicios.ver',
    'servicios.gestionar'
);

-- PERMITIR CONSULTA A RECEPCIONISTAS Y VETERINARIOS

INSERT IGNORE INTO roles_permisos (
    id_rol,
    id_permiso
)
SELECT
    r.id_rol,
    p.id_permiso
FROM roles r
CROSS JOIN permisos p
WHERE r.nombre IN (
    'recepcionista',
    'veterinario'
)
AND p.codigo = 'servicios.ver';