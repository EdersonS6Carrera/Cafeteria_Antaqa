package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.UsuarioDto;
import com.antaqa.cafe.entity.Rol;
import java.util.List;

public interface UsuarioService {
    List<UsuarioDto> findAll();
    List<UsuarioDto> findActive();
    UsuarioDto findById(Long id);
    UsuarioDto save(UsuarioDto usuarioDto);
    UsuarioDto update(Long id, UsuarioDto usuarioDto);
    void delete(Long id);
    List<Rol> findAllRoles();
}
