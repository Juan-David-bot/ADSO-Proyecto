package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.petzone.backend.enums.EstadoPedido;
import com.petzone.backend.enums.EstadoPedidoConverter;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_direccion")
    private Direccion direccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @Column(name = "codigo", nullable = false,
            unique = true, length = 40)
    private String codigo;

    @Column(name = "destinatario", nullable = false,
            length = 160)
    private String destinatario;

    @Column(name = "telefono_entrega", nullable = false,
            length = 20)
    private String telefonoEntrega;

    @Column(name = "direccion_entrega", nullable = false,
            length = 500)
    private String direccionEntrega;

    @Column(name = "subtotal", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "costo_envio", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal costoEnvio = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2,
            insertable = false, updatable = false)
    private BigDecimal total;

    @Convert(converter = EstadoPedidoConverter.class)
    @Column(name = "estado", nullable = false,
            columnDefinition = """
                ENUM(
                    'Pendiente',
                    'Confirmado',
                    'En preparación',
                    'Enviado',
                    'Entregado',
                    'Cancelado'
                )
                """)
    private EstadoPedido estado = EstadoPedido.Pendiente;

    @Column(name = "stock_descontado", nullable = false)
    private boolean stockDescontado = false;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "fecha_pedido",
            insertable = false, updatable = false)
    private LocalDateTime fechaPedido;

    @Column(name = "fecha_actualizacion",
            insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

}