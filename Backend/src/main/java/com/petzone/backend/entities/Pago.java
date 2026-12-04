package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.petzone.backend.enums.MetodoPago;
import com.petzone.backend.enums.EstadoPago;
import com.petzone.backend.enums.EstadoPagoConverter;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido")
    private Pedido pedido;

    @Column(name = "id_cita")
    private Integer idCita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @Column(name = "codigo", nullable = false,
            unique = true, length = 40)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo", nullable = false)
    private MetodoPago metodo;

    @Column(name = "monto", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal monto;

    @Convert(converter = EstadoPagoConverter.class)
    @Column(name = "estado", nullable = false,
            columnDefinition = """
                ENUM(
                    'Pendiente',
                    'Aprobado',
                    'Rechazado',
                    'Reembolso pendiente',
                    'Reembolsado',
                    'Anulado'
                )
                """)
    private EstadoPago estado = EstadoPago.Pendiente;

    @Column(name = "referencia", length = 150)
    private String referencia;

    @Column(name = "proveedor_pago", length = 80)
    private String proveedorPago;

    @Column(name = "fecha_registro",
            insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "fecha_actualizacion",
            insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

}