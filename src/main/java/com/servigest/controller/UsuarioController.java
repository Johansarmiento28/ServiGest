package com.servigest.controller;

import com.servigest.model.Rol;
import com.servigest.model.Usuario;
import com.servigest.repository.RolRepository;
import com.servigest.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             RolRepository rolRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolRepository.findAll());
        return "usuario-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario usuario,
                          @RequestParam Long rolId,
                          RedirectAttributes redirect) {

        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {
            redirect.addFlashAttribute("error", "El nombre de usuario ya existe");
            return "redirect:/admin/usuarios/nuevo";
        }

        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(true);
        usuario.setRoles(new HashSet<>());
        usuario.getRoles().add(rol);

        usuarioRepository.save(usuario);

        redirect.addFlashAttribute("mensaje", "Usuario registrado correctamente");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        usuarioRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje", "Usuario eliminado correctamente");
        return "redirect:/admin/usuarios";
    }
}

