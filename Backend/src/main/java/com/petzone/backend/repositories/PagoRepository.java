package com.petzone.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.petzone.backend.entities.Pago;
import com.petzone.backend.enums.EstadoPago;

@Repository
public interface PagoRepository
        extends JpaRepository<Pago, Integer> {

    // CONSULTAS GENERALES

    List<Pago> findAllByOrderByFechaRegistroDesc();

    Optional<Pago> findByCodigo(String codigo);

    Optional<Pago> findByProveedorPagoAndReferencia(
        String proveedorPago,
        String referencia
    );

    // PAGOS DE PEDIDOS

    List<Pago>
        findByPedido_IdPedidoOrderByFechaRegistroDesc(
            Integer idPedido
        );

    boolean existsByPedido_IdPedidoAndEstado(
        Integer idPedido,
        EstadoPago estado
    );

    List<Pago>
        findByPedido_Cliente_IdClienteOrderByFechaRegistroDesc(
            Integer idCliente
        );

    Optional<Pago>
        findByIdPagoAndPedido_Cliente_IdCliente(
            Integer idPago,
            Integer idCliente
        );

    // PAGOS DE CITAS VETERINARIAS

    List<Pago> findByIdCitaOrderByFechaRegistroDesc(
        Integer idCita
    );

    boolean existsByIdCitaAndEstado(
        Integer idCita,
        EstadoPago estado
    );

    List<Pago>
        findByIdCitaIsNotNullOrderByFechaRegistroDesc();

    @Query("""
        SELECT p FROM Pago p, CitaVeterinaria c
        WHERE p.idCita = c.idCita
        AND c.cliente.idCliente = :idCliente
        ORDER BY p.fechaRegistro DESC
    """)
    List<Pago> listarPagosCitasCliente(
        @Param("idCliente") Integer idCliente
    );

    @Query("""
        SELECT p FROM Pago p, CitaVeterinaria c
        WHERE p.idCita = c.idCita
        AND p.idPago = :idPago
        AND c.cliente.idCliente = :idCliente
    """)
    Optional<Pago> buscarPagoCitaCliente(

        @Param("idPago") Integer idPago,

        @Param("idCliente") Integer idCliente

    );

}