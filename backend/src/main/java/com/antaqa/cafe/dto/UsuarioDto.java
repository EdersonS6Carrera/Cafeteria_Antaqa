package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDto {
    private Long idUsuario;
    private Integer idRol;
    private String rolNombre;
    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;
    private String correo;
    private String username;
    private String password; // optional, only used when saving/modifying
    private String fotoUrl;
    private Boolean activo;
}
