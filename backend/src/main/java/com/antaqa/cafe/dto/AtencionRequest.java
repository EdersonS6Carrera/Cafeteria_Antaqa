package com.antaqa.cafe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtencionRequest {
    private Long idMesa;
    private String tipoAtencion; // MESA, PARA_LLEVAR
}
