package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Cliente;
import com.petzone.backend.enums.TipoDocumento;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface ClienteRepository
        extends JpaRepository<Cliente, Integer> {

    Optional<Cliente> findByUsuario_IdUsuario(
        Integer idUsuario
    );

    Optional<Cliente> findByUsuario_CorreoIgnoreCase(
        String correo
    );

    Optional<Cliente> findByTipoDocumentoAndNumeroDocumento(
        TipoDocumento tipoDocumento,
        String numeroDocumento
    );

    boolean existsByTipoDocumentoAndNumeroDocumento(
        TipoDocumento tipoDocumento,
        String numeroDocumento
    );

    boolean existsByUsuario_IdUsuario(
        Integer idUsuario
    );

    List<Cliente> findByUsuario_Estado(
        EstadoRegistro estado
    );
}