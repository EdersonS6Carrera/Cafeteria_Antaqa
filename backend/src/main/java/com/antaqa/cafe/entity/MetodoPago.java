package com.antaqa.cafe.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "metodo_pago")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetodoPago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_metodo_pago")
    private Integer idMetodoPago;

    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Column(name = "requiere_referencia", nullable = false)
    private Boolean requiereReferencia = false;

    @Column(nullable = false)
    private Boolean activo = true;
}
