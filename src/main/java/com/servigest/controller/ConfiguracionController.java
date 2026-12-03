package com.servigest.controller;

import com.servigest.model.Usuario;
import com.servigest.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/configuracion")
public class ConfiguracionController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public ConfiguracionController(UsuarioRepository usuarioRepository,
                                   PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String configuracion() {
        return "configuracion";
    }

    @GetMapping("/contrasena")
    public String formulario() {
        return "cambiar-contrasena";
    }

    @PostMapping("/contrasena")
    public String cambiarContrasena(
            Authentication authentication,
            @RequestParam String actual,
            @RequestParam String nueva,
            @RequestParam String confirmar,
            RedirectAttributes redirect,
            Model model) {

        Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (!passwordEncoder.matches(actual, usuario.getPassword())) {
            model.addAttribute("error", "La contraseña actual es incorrecta");
            return "cambiar-contrasena";
        }

        if (nueva.length() < 6) {
            model.addAttribute("error", "La nueva contraseña debe tener mínimo 6 caracteres");
            return "cambiar-contrasena";
        }

        if (!nueva.equals(confirmar)) {
            model.addAttribute("error", "Las contraseñas nuevas no coinciden");
            return "cambiar-contrasena";
        }

        usuario.setPassword(passwordEncoder.encode(nueva));
        usuarioRepository.save(usuario);

        redirect.addFlashAttribute("mensaje", "Contraseña actualizada correctamente");
        return "redirect:/configuracion";
    }
}

