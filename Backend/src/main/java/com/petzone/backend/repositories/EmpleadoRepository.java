package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Empleado;
import com.petzone.backend.enums.TipoDocumentoEmpleado;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface EmpleadoRepository
        extends JpaRepository<Empleado, Integer> {

    Optional<Empleado> findByUsuario_IdUsuario(
        Integer idUsuario
    );

    Optional<Empleado> findByUsuario_CorreoIgnoreCase(
        String correo
    );

    Optional<Empleado> findByTipoDocumentoAndNumeroDocumento(
        TipoDocumentoEmpleado tipoDocumento,
        String numeroDocumento
    );

    boolean existsByTipoDocumentoAndNumeroDocumento(
        TipoDocumentoEmpleado tipoDocumento,
        String numeroDocumento
    );

    boolean existsByTarjetaProfesional(
        String tarjetaProfesional
    );

    boolean existsByUsuario_IdUsuario(
        Integer idUsuario
    );

    List<Empleado> findByUsuario_Estado(
        EstadoRegistro estado
    );

    @Query("""
        SELECT DISTINCT e
        FROM Empleado e
        WHERE e.usuario.idUsuario IN (
            SELECT ur.usuario.idUsuario
            FROM UsuarioRol ur
            WHERE ur.rol.nombre = :nombreRol
            AND ur.rol.estado = :estado
        )
        AND e.usuario.estado = :estado
    """)
    List<Empleado> buscarPorRolActivo(
        @Param("nombreRol") String nombreRol,
        @Param("estado") EstadoRegistro estado
    );
}