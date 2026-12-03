package com.servigest.controller;

import com.servigest.repository.ClienteRepository;
import com.servigest.repository.TrabajadorRepository;
import com.servigest.repository.ServicioRepository;
import com.servigest.repository.OperacionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reportes")
public class ReporteController {

    private final ClienteRepository clienteRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final ServicioRepository servicioRepository;
    private final OperacionRepository operacionRepository;

    public ReporteController(ClienteRepository clienteRepository,
                             TrabajadorRepository trabajadorRepository,
                             ServicioRepository servicioRepository,
                             OperacionRepository operacionRepository) {
        this.clienteRepository = clienteRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.servicioRepository = servicioRepository;
        this.operacionRepository = operacionRepository;
    }

    @GetMapping
    public String reportes(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("trabajadores", trabajadorRepository.findAll());
        model.addAttribute("servicios", servicioRepository.findAll());
        model.addAttribute("operaciones", operacionRepository.findAll());

        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("totalTrabajadores", trabajadorRepository.count());
        model.addAttribute("totalServicios", servicioRepository.count());
        model.addAttribute("totalOperaciones", operacionRepository.count());

        return "reportes";
    }
}

