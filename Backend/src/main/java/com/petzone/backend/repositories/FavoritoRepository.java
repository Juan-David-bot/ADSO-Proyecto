package com.petzone.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.petzone.backend.entities.Favorito;
import com.petzone.backend.entities.FavoritoId;

@Repository
public interface FavoritoRepository
        extends JpaRepository<Favorito, FavoritoId> {

    List<Favorito> findByCliente_IdCliente(
        Integer idCliente
    );

}