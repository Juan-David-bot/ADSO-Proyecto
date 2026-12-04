package com.petzone.backend.services;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import com.petzone.backend.dto.FavoritoDTO;

import com.petzone.backend.entities.*;
import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;

    private final ProductoRepository productoRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    // LISTAR FAVORITOS

    @Transactional(readOnly = true)
    public List<FavoritoDTO> listar(String correo) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "favoritos.gestionar"
        );

        return listarFavoritos(cliente);

    }

    // AGREGAR FAVORITO

    public List<FavoritoDTO> agregar(
            String correo,
            Integer idProducto
    ) {

        Cliente cliente = obtenerClienteBloqueado(
            correo
        );

        Producto producto = productoRepository
                .buscarProductoPublico(
                    idProducto,
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no disponible"
                    )
                );

        FavoritoId id = new FavoritoId(

            cliente.getIdCliente(),

            producto.getIdProducto()

        );

        boolean existe =
                favoritoRepository.existsById(id);

        if (!existe) {

            Favorito favorito = new Favorito(
                cliente,
                producto
            );

            favoritoRepository.saveAndFlush(favorito);

        }

        return listarFavoritos(cliente);

    }

    // ELIMINAR FAVORITO

    public List<FavoritoDTO> eliminar(
            String correo,
            Integer idProducto
    ) {

        Cliente cliente = obtenerClienteBloqueado(
            correo
        );

        FavoritoId id = new FavoritoId(

            cliente.getIdCliente(),

            idProducto

        );

        favoritoRepository.findById(id)
                .ifPresent(favoritoRepository::delete);

        favoritoRepository.flush();

        return listarFavoritos(cliente);

    }

    // OBTENER CLIENTE BLOQUEADO

    private Cliente obtenerClienteBloqueado(
            String correo
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "favoritos.gestionar"
        );

        entityManager.lock(
            cliente,
            LockModeType.PESSIMISTIC_WRITE
        );

        return cliente;

    }

    // LISTAR FAVORITOS DEL CLIENTE

    private List<FavoritoDTO> listarFavoritos(
            Cliente cliente
    ) {

        return favoritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONVERTIR FAVORITO A DTO

    private FavoritoDTO convertirDTO(
            Favorito favorito
    ) {

        Producto producto = favorito.getProducto();

        boolean disponible =
                producto.getEstado() == EstadoRegistro.activo
                &&
                producto.getCategoria().getEstado()
                    == EstadoRegistro.activo
                &&
                producto.getStock() > 0;

        return new FavoritoDTO(

            producto.getIdProducto(),

            producto.getCategoria().getIdCategoria(),

            producto.getCategoria().getNombre(),

            producto.getNombre(),

            producto.getMarca(),

            producto.getImagen(),

            producto.getEspecie(),

            producto.getPrecio(),

            producto.getStock(),

            disponible

        );

    }

}