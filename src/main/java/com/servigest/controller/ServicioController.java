package com.servigest.controller;

import com.servigest.model.Servicio;
import com.servigest.repository.ServicioRepository;
import com.servigest.repository.TipoServicioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/servicios")
public class ServicioController {

    private final ServicioRepository servicioRepository;
    private final TipoServicioRepository tipoServicioRepository;

    public ServicioController(ServicioRepository servicioRepository,
                              TipoServicioRepository tipoServicioRepository) {
        this.servicioRepository = servicioRepository;
        this.tipoServicioRepository = tipoServicioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicios", servicioRepository.findAll());
        return "servicios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("tipos", tipoServicioRepository.findAll());
        return "servicio-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Servicio servicio,
                          @RequestParam Long tipoId,
                          RedirectAttributes redirect) {
        servicio.setTipoServicio(tipoServicioRepository.findById(tipoId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo no encontrado")));
        servicio.setActivo(true);
        servicioRepository.save(servicio);
        redirect.addFlashAttribute("mensaje", "Servicio registrado correctamente");
        return "redirect:/admin/servicios";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado"));

        model.addAttribute("servicio", servicio);
        model.addAttribute("tipos", tipoServicioRepository.findAll());
        return "servicio-form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute Servicio servicio,
                             @RequestParam Long tipoId,
                             RedirectAttributes redirect) {
        servicio.setTipoServicio(tipoServicioRepository.findById(tipoId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo no encontrado")));
        servicioRepository.save(servicio);
        redirect.addFlashAttribute("mensaje", "Servicio actualizado correctamente");
        return "redirect:/admin/servicios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        servicioRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje", "Servicio eliminado correctamente");
        return "redirect:/admin/servicios";
    }
}

