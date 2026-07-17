package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.UsuarioDto;
import com.antaqa.cafe.entity.Rol;
import com.antaqa.cafe.entity.Usuario;
import com.antaqa.cafe.repository.RolRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<UsuarioDto> findAll() {
        return usuarioRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UsuarioDto> findActive() {
        return usuarioRepository.findByActivoTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public UsuarioDto findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        return mapToDto(usuario);
    }

    @Override
    public UsuarioDto save(UsuarioDto dto) {
        validateUniqueFields(null, dto.getUsername(), dto.getCorreo(), dto.getDni());

        Rol rol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + dto.getIdRol()));

        Usuario usuario = Usuario.builder()
                .rol(rol)
                .nombres(dto.getNombres())
                .apellidos(dto.getApellidos())
                .dni(dto.getDni())
                .telefono(dto.getTelefono())
                .correo(dto.getCorreo())
                .username(dto.getUsername())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .fotoUrl(dto.getFotoUrl())
                .activo(true)
                .build();

        return mapToDto(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioDto update(Long id, UsuarioDto dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

        validateUniqueFields(id, dto.getUsername(), dto.getCorreo(), dto.getDni());

        Rol rol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + dto.getIdRol()));

        usuario.setRol(rol);
        usuario.setNombres(dto.getNombres());
        usuario.setApellidos(dto.getApellidos());
        usuario.setDni(dto.getDni());
        usuario.setTelefono(dto.getTelefono());
        usuario.setCorreo(dto.getCorreo());
        usuario.setUsername(dto.getUsername());
        usuario.setFotoUrl(dto.getFotoUrl());
        usuario.setActivo(dto.getActivo() != null ? dto.getActivo() : usuario.getActivo());

        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        return mapToDto(usuarioRepository.save(usuario));
    }

    @Override
    public void delete(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

        if (isAssociatedWithSales(id)) {
            // Soft delete
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
        } else {
            // Hard delete
            usuarioRepository.delete(usuario);
        }
    }

    @Override
    public List<Rol> findAllRoles() {
        return rolRepository.findAll();
    }

    private boolean isAssociatedWithSales(Long idUsuario) {
        // Check Atencion
        String sqlAtencion = "SELECT COUNT(*) FROM atencion WHERE id_mesero = ?";
        Integer countAtencion = jdbcTemplate.queryForObject(sqlAtencion, Integer.class, idUsuario);
        if (countAtencion != null && countAtencion > 0) return true;

        // Check Comprobante
        String sqlComprobante = "SELECT COUNT(*) FROM comprobante WHERE id_cajero = ?";
        Integer countComprobante = jdbcTemplate.queryForObject(sqlComprobante, Integer.class, idUsuario);
        if (countComprobante != null && countComprobante > 0) return true;

        // Check TurnoCaja
        String sqlTurno = "SELECT COUNT(*) FROM turno_caja WHERE id_cajero = ?";
        Integer countTurno = jdbcTemplate.queryForObject(sqlTurno, Integer.class, idUsuario);
        if (countTurno != null && countTurno > 0) return true;

        // Check Comanda (cocina or entrega)
        String sqlComandaCocina = "SELECT COUNT(*) FROM comanda WHERE id_usuario_cocina = ? OR id_usuario_entrega = ?";
        Integer countComanda = jdbcTemplate.queryForObject(sqlComandaCocina, Integer.class, idUsuario, idUsuario);
        if (countComanda != null && countComanda > 0) return true;

        return false;
    }

    private void validateUniqueFields(Long id, String username, String correo, String dni) {
        Optional<Usuario> byUsername = usuarioRepository.findByUsername(username);
        if (byUsername.isPresent() && (id == null || !byUsername.get().getIdUsuario().equals(id))) {
            throw new RuntimeException("El nombre de usuario ya está registrado");
        }

        Optional<Usuario> byCorreo = usuarioRepository.findByCorreo(correo);
        if (byCorreo.isPresent() && (id == null || !byCorreo.get().getIdUsuario().equals(id))) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Optional<Usuario> byDni = usuarioRepository.findByDni(dni);
        if (byDni.isPresent() && (id == null || !byDni.get().getIdUsuario().equals(id))) {
            throw new RuntimeException("El DNI ya está registrado");
        }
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
