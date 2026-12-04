package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.UsuarioRol;
import com.petzone.backend.entities.UsuarioRolId;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface UsuarioRolRepository
        extends JpaRepository<UsuarioRol, UsuarioRolId> {

    List<UsuarioRol> findByUsuario_IdUsuario(
        Integer idUsuario
    );

    List<UsuarioRol> findByRol_IdRol(
        Integer idRol
    );

    boolean existsByUsuario_IdUsuarioAndRol_IdRol(
        Integer idUsuario,
        Integer idRol
    );

    boolean existsByRol_Nombre(String nombre);

    long countByRol_IdRol(Integer idRol);

    @Query("""
        SELECT DISTINCT ur.rol.nombre
        FROM UsuarioRol ur
        WHERE ur.usuario.idUsuario = :idUsuario
        AND ur.usuario.estado = :estado
        AND ur.rol.estado = :estado
    """)
    List<String> obtenerRolesActivos(
        @Param("idUsuario") Integer idUsuario,
        @Param("estado") EstadoRegistro estado
    );
}