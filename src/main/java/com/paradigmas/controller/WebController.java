package com.paradigmas.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.paradigmas.aspect.AspectEventRecorder;
import com.paradigmas.service.GreetingService;
import com.paradigmas.service.TiendaService;

@Controller
public class WebController {

    @Autowired
    private TiendaService tiendaService;

    @Autowired
    private GreetingService greetingService;

    @Autowired
    private AspectEventRecorder recorder;

    @GetMapping("/")
    public String home() {
        return "redirect:/productos";
    }

    @GetMapping("/productos")
    public String productos(Model model) {
        model.addAttribute("productos", tiendaService.listarInventario());
        model.addAttribute("activeTab", "productos");
        return "productos";
    }

    @GetMapping("/comprar")
    public String comprarForm(Model model) {
        model.addAttribute("nombres", tiendaService.nombresDisponibles());
        model.addAttribute("activeTab", "comprar");
        return "comprar";
    }

    @PostMapping("/comprar")
    public String comprar(@RequestParam String producto,
                          @RequestParam int cantidad,
                          RedirectAttributes redirect) {
        try {
            String resultado = tiendaService.comprarProducto(producto, cantidad);
            redirect.addFlashAttribute("mensaje", resultado);
            redirect.addFlashAttribute("exito", true);
        } catch (Exception e) {
            redirect.addFlashAttribute("mensaje", e.getMessage());
            redirect.addFlashAttribute("exito", false);
        }
        return "redirect:/comprar";
    }

    @GetMapping("/aspectos")
    public String aspectos(Model model) {
        model.addAttribute("eventos", recorder.getEvents());
        model.addAttribute("activeTab", "aspectos");
        return "aspectos";
    }

    @PostMapping("/aspectos/limpiar")
    public String limpiar() {
        recorder.clear();
        return "redirect:/aspectos";
    }

    @PostMapping("/aspectos/demo-exito")
    public String demoExito(RedirectAttributes redirect) {
        try {
            tiendaService.comprarProducto("Laptop", 1);
            redirect.addFlashAttribute("mensaje", "Compra demo realizada con éxito");
            redirect.addFlashAttribute("exito", true);
        } catch (Exception e) {
            redirect.addFlashAttribute("mensaje", e.getMessage());
            redirect.addFlashAttribute("exito", false);
        }
        return "redirect:/aspectos";
    }

    @PostMapping("/aspectos/demo-error")
    public String demoError(RedirectAttributes redirect) {
        try {
            tiendaService.comprarProducto("Smartphone", 0);
        } catch (Exception e) {
            redirect.addFlashAttribute("mensaje", "Error simulado (esperado): " + e.getMessage());
            redirect.addFlashAttribute("exito", false);
        }
        return "redirect:/aspectos";
    }

    @PostMapping("/aspectos/demo-saludo")
    public String demoSaludo(RedirectAttributes redirect) {
        String saludo = greetingService.sayHello("Visitante");
        redirect.addFlashAttribute("mensaje", saludo);
        redirect.addFlashAttribute("exito", true);
        return "redirect:/aspectos";
    }
}
