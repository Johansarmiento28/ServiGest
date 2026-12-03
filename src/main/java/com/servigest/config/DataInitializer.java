package com.servigest.config;

import com.servigest.model.Rol;
import com.servigest.model.Usuario;
import com.servigest.repository.RolRepository;
import com.servigest.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner inicializarDatos(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            Rol admin = rolRepository.findAll().stream()
                    .filter(r -> r.getNombre().equals("ADMIN"))
                    .findFirst()
                    .orElseGet(() -> rolRepository.save(new Rol("ADMIN")));

            rolRepository.findAll().stream()
                    .filter(r -> r.getNombre().equals("USER"))
                    .findFirst()
                    .orElseGet(() -> rolRepository.save(new Rol("USER")));

            if (usuarioRepository.findByUsername("admin").isEmpty()) {

                Usuario usuario = new Usuario();
                usuario.setUsername("admin");
                usuario.setPassword(passwordEncoder.encode("Admin123*"));
                usuario.setActivo(true);
                usuario.setRoles(new HashSet<>());
                usuario.getRoles().add(admin);

                usuarioRepository.save(usuario);
            }
        };
    }
}