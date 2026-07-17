package com.antaqa.cafe.repository;

import com.antaqa.cafe.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByCorreo(String correo);
    Optional<Usuario> findByDni(String dni);
    List<Usuario> findByRolNombre(String rolNombre);
    List<Usuario> findByActivoTrue();
}
