package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.RolPermiso;
import com.petzone.backend.entities.RolPermisoId;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface RolPermisoRepository
        extends JpaRepository<RolPermiso, RolPermisoId> {

    List<RolPermiso> findByRol_IdRol(
        Integer idRol
    );

    boolean existsByRol_IdRolAndPermiso_IdPermiso(
        Integer idRol,
        Integer idPermiso
    );

    @Query("""
        SELECT DISTINCT rp.permiso.codigo
        FROM RolPermiso rp
        WHERE rp.rol.idRol IN (
            SELECT ur.rol.idRol
            FROM UsuarioRol ur
            WHERE ur.usuario.idUsuario = :idUsuario
            AND ur.usuario.estado = :estado
        )
        AND rp.rol.estado = :estado
        AND rp.permiso.estado = :estado
    """)
    List<String> obtenerPermisosActivos(
        @Param("idUsuario") Integer idUsuario,
        @Param("estado") EstadoRegistro estado
    );
}