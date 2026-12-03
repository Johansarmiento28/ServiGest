package com.servigest.controller;

import com.servigest.model.*;
import com.servigest.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Controller
@RequestMapping("/admin/operaciones")
public class OperacionController {

    private final OperacionRepository operacionRepository;
    private final ClienteRepository clienteRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final ServicioRepository servicioRepository;

    public OperacionController(
            OperacionRepository operacionRepository,
            ClienteRepository clienteRepository,
            TrabajadorRepository trabajadorRepository,
            ServicioRepository servicioRepository) {
        this.operacionRepository = operacionRepository;
        this.clienteRepository = clienteRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.servicioRepository = servicioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("operaciones", operacionRepository.findAll());
        return "operaciones";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        cargarListas(model);
        model.addAttribute("operacion", new Operacion());
        return "operacion-form";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Long clienteId,
            @RequestParam Long trabajadorId,
            @RequestParam Long servicioId,
            @RequestParam Integer cantidad,
            @RequestParam(required = false) String observaciones,
            RedirectAttributes redirect) {

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new IllegalArgumentException("Trabajador no encontrado"));

        Servicio servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado"));

        if (cantidad == null || cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        BigDecimal subtotal = servicio.getPrecio()
                .multiply(BigDecimal.valueOf(cantidad));

        DetalleOperacion detalle = new DetalleOperacion();
        detalle.setServicio(servicio);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(servicio.getPrecio());
        detalle.setSubtotal(subtotal);

        Operacion operacion = new Operacion();
        operacion.setFecha(LocalDateTime.now());
        operacion.setCliente(cliente);
        operacion.setTrabajador(trabajador);
        operacion.setObservaciones(observaciones);
        operacion.setTotal(subtotal);
        operacion.setDetalles(new ArrayList<>());

        detalle.setOperacion(operacion);
        operacion.getDetalles().add(detalle);

        operacionRepository.save(operacion);

        redirect.addFlashAttribute("mensaje", "Operación registrada correctamente");
        return "redirect:/admin/operaciones";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirect) {
        operacionRepository.deleteById(id);
        redirect.addFlashAttribute("mensaje", "Operación eliminada correctamente");
        return "redirect:/admin/operaciones";
    }

    private void cargarListas(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("trabajadores", trabajadorRepository.findAll());
        model.addAttribute("servicios", servicioRepository.findAll());
    }
}

