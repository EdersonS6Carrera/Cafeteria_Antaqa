package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MesaDto {
    private Long idMesa;
    private String codigo;
    private Integer numero;
    private Integer capacidad;
    private String ubicacion;
    private Boolean activo;
}
