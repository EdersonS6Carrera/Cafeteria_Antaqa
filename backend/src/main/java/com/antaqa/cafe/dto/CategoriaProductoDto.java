package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaProductoDto {
    private Long idCategoria;
    private String nombre;
    private String descripcion;
    private Boolean activo;
}
