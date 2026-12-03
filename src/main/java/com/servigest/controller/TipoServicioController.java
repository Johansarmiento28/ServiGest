package com.servigest.controller;

import com.servigest.model.TipoServicio;
import com.servigest.repository.TipoServicioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tipos-servicio")
public class TipoServicioController {

    private final TipoServicioRepository tipoServicioRepository;

    public TipoServicioController(TipoServicioRepository tipoServicioRepository) {
        this.tipoServicioRepository = tipoServicioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tipos", tipoServicioRepository.findAll());
        return "tipos-servicio";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("tipo", new TipoServicio());
        return "tipo-servicio-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute TipoServicio tipo,
                          RedirectAttributes redirect) {
        tipo.setActivo(true);
        tipoServicioRepository.save(tipo);
        redirect.addFlashAttribute("mensaje", "Tipo de servicio registrado correctamente");
        return "redirect:/admin/tipos-servicio";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        TipoServicio tipo = tipoServicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo no encontrado"));
        model.addAttribute("tipo", tipo);
        return "tipo-servicio-form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute TipoServicio tipo,
                             RedirectAttributes redirect) {
        tipoServicioRepository.save(tipo);
        redirect.addFlashAttribute("mensaje", "Tipo de servicio actualizado correctamente");
        return "redirect:/admin/tipos-servicio";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        tipoServicioRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje", "Tipo de servicio eliminado correctamente");
        return "redirect:/admin/tipos-servicio";
    }
}

