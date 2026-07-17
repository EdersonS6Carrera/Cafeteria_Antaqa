package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.UsuarioDto;
import com.antaqa.cafe.entity.Usuario;
import com.antaqa.cafe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/perfil")
@PreAuthorize("isAuthenticated()")
public class PerfilController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<UsuarioDto> getProfile(Principal principal) {
        Usuario usuario = usuarioRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return ResponseEntity.ok(mapToDto(usuario));
    }

    @PutMapping
    public ResponseEntity<UsuarioDto> updateProfile(@RequestBody UsuarioDto dto, Principal principal) {
        Usuario usuario = usuarioRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setNombres(dto.getNombres());
        usuario.setApellidos(dto.getApellidos());
        usuario.setDni(dto.getDni());
        usuario.setTelefono(dto.getTelefono());
        usuario.setCorreo(dto.getCorreo());
        usuario.setFotoUrl(dto.getFotoUrl());

        return ResponseEntity.ok(mapToDto(usuarioRepository.save(usuario)));
    }

    private UsuarioDto mapToDto(Usuario usuario) {
        return UsuarioDto.builder()
                .idUsuario(usuario.getIdUsuario())
                .idRol(usuario.getRol().getIdRol())
                .rolNombre(usuario.getRol().getNombre())
                .nombres(usuario.getNombres())
                .apellidos(usuario.getApellidos())
                .dni(usuario.getDni())
                .telefono(usuario.getTelefono())
                .correo(usuario.getCorreo())
                .username(usuario.getUsername())
                .fotoUrl(usuario.getFotoUrl())
                .activo(usuario.getActivo())
                .build();
    }
}
