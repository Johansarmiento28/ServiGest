package com.servigest.controller;

import com.servigest.model.Cliente;
import com.servigest.repository.ClienteRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        return "clientes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Cliente cliente,
                          RedirectAttributes redirect) {
        cliente.setActivo(true);
        clienteRepository.save(cliente);
        redirect.addFlashAttribute("mensaje", "Cliente registrado correctamente");
        return "redirect:/admin/clientes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        model.addAttribute("cliente", cliente);
        return "cliente-form";
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute Cliente cliente,
                             RedirectAttributes redirect) {
        clienteRepository.save(cliente);
        redirect.addFlashAttribute("mensaje", "Cliente actualizado correctamente");
        return "redirect:/admin/clientes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        clienteRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje", "Cliente eliminado correctamente");
        return "redirect:/admin/clientes";
    }
}

