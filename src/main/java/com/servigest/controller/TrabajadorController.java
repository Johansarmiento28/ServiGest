package com.servigest.controller;

import com.servigest.model.Trabajador;
import com.servigest.repository.TrabajadorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/trabajadores")
public class TrabajadorController {

    private final TrabajadorRepository trabajadorRepository;

    public TrabajadorController(TrabajadorRepository trabajadorRepository) {
        this.trabajadorRepository = trabajadorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("trabajadores", trabajadorRepository.findAll());
        return "trabajadores";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("trabajador", new Trabajador());
        return "trabajador-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Trabajador trabajador,
                          RedirectAttributes redirect) {
        trabajador.setActivo(true);
        trabajadorRepository.save(trabajador);
        redirect.addFlashAttribute("mensaje",
                "Trabajador registrado correctamente");
        return "redirect:/admin/trabajadores";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Trabajador trabajador = trabajadorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Trabajador no encontrado"));

        model.addAttribute("trabajador", trabajador);
        return "trabajador-form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute Trabajador trabajador,
                             RedirectAttributes redirect) {
        trabajadorRepository.save(trabajador);
        redirect.addFlashAttribute("mensaje",
                "Trabajador actualizado correctamente");
        return "redirect:/admin/trabajadores";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        trabajadorRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje",
                "Trabajador eliminado correctamente");
        return "redirect:/admin/trabajadores";
    }
}

