package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.enums.EstadoRegistro;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    List<Usuario> findByEstado(EstadoRegistro estado);

    List<Usuario> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
        String nombre,
        String apellido
    );
}