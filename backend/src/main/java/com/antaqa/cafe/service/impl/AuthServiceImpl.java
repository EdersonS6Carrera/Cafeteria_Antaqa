package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.LoginRequest;
import com.antaqa.cafe.dto.LoginResponse;
import com.antaqa.cafe.entity.Rol;
import com.antaqa.cafe.entity.Usuario;
import com.antaqa.cafe.repository.RolRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.security.JwtUtils;
import com.antaqa.cafe.service.AuthService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Usuario usuario = usuarioRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtUtils.generateJwtToken(usuario.getUsername(), usuario.getRol().getNombre());

        return LoginResponse.builder()
                .token(token)
                .idUsuario(usuario.getIdUsuario())
                .username(usuario.getUsername())
                .nombres(usuario.getNombres())
                .apellidos(usuario.getApellidos())
                .rol(usuario.getRol().getNombre())
                .build();
    }

    @Override
    @PostConstruct
    public void seedInitialAdmin() {
        if (usuarioRepository.count() == 0) {
            log.info("No users found in database. Seeding initial accounts...");
            
            // Seed Rol if they don't exist (they should be there via SQL script but let's be safe)
            Rol adminRol = getOrCreateRol("ADMINISTRADOR", "Gestiona usuarios, roles, productos y mesas.");
            Rol meseroRol = getOrCreateRol("MESERO", "Inicia atenciones, registra pedidos y entrega comandas.");
            Rol cocinaRol = getOrCreateRol("COCINA", "Acepta, prepara y marca las comandas como listas.");
            Rol cajeroRol = getOrCreateRol("CAJERO", "Abre y cierra caja, registra pagos y comprobantes.");

            // Create initial admin
            Usuario admin = Usuario.builder()
                    .rol(adminRol)
                    .nombres("Administrador")
                    .apellidos("Sistema")
                    .dni("12345678")
                    .telefono("999999999")
                    .correo("admin@antaqacafe.com")
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .activo(true)
                    .build();
            usuarioRepository.save(admin);
            log.info("Admin user created (username: admin, password: admin123)");

            // Create demo mesero
            Usuario mesero = Usuario.builder()
                    .rol(meseroRol)
                    .nombres("Mesero")
                    .apellidos("Demo")
                    .dni("22345678")
                    .telefono("988888888")
                    .correo("mesero@antaqacafe.com")
                    .username("mesero")
                    .passwordHash(passwordEncoder.encode("mesero123"))
                    .activo(true)
                    .build();
            usuarioRepository.save(mesero);
            log.info("Mesero user created (username: mesero, password: mesero123)");

            // Create demo cocina
            Usuario cocina = Usuario.builder()
                    .rol(cocinaRol)
                    .nombres("Cocinero")
                    .apellidos("Demo")
                    .dni("32345678")
                    .telefono("977777777")
                    .correo("cocina@antaqacafe.com")
                    .username("cocina")
                    .passwordHash(passwordEncoder.encode("cocina123"))
                    .activo(true)
                    .build();
            usuarioRepository.save(cocina);
            log.info("Cocina user created (username: cocina, password: cocina123)");

            // Create demo cajero
            Usuario cajero = Usuario.builder()
                    .rol(cajeroRol)
                    .nombres("Cajero")
                    .apellidos("Demo")
                    .dni("42345678")
                    .telefono("966666666")
                    .correo("cajero@antaqacafe.com")
                    .username("cajero")
                    .passwordHash(passwordEncoder.encode("cajero123"))
                    .activo(true)
                    .build();
            usuarioRepository.save(cajero);
            log.info("Cajero user created (username: cajero, password: cajero123)");
        }
    }

    private Rol getOrCreateRol(String nombre, String descripcion) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .nombre(nombre)
                        .descripcion(descripcion)
                        .activo(true)
                        .build()));
    }
}
