package com.antaqa.cafe.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "atencion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Atencion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atencion")
    private Long idAtencion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_mesero", nullable = false)
    private Usuario mesero;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_mesa")
    private Mesa mesa;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_atencion", nullable = false)
    private TipoAtencion tipoAtencion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoAtencion estado = EstadoAtencion.ABIERTA;

    @Column(name = "fecha_apertura", nullable = false, updatable = false)
    private LocalDateTime fechaApertura = LocalDateTime.now();

    @Column(name = "fecha_solicitud_cobro")
    private LocalDateTime fechaSolicitudCobro;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "id_mesa_atencion_activa", insertable = false, updatable = false)
    private Long idMesaAtencionActiva;
}
