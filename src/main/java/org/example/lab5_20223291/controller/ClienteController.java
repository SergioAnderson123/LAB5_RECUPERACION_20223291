package org.example.lab5_20223291.controller;


import jakarta.validation.Valid;
import org.example.lab5_20223291.entity.Customer;
import org.example.lab5_20223291.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customer")

public class ClienteController {

    @Autowired
    ClienteRepository clienteRepository;

    @GetMapping(value = {"", "/"})
    public String listaClientes(Model model) {
        model.addAttribute("listaCustomers", clienteRepository.findAll());
        return "customer/list";
    }

    @GetMapping("/new")
    public String nuevoCliente(@ModelAttribute("customer") Customer customer , Model model) {
        model.addAttribute("accion", "Crear");
        return "customer/form";
    }

    @GetMapping("/edit")
    public String editarCliente(@RequestParam("id") int id,
                                @ModelAttribute("customer") Customer customer,
                                Model model) {

        Customer existente = clienteRepository.findById(id).orElse(null);
        if (existente == null) return "redirect:/customer";
        // Copiamos los datos al ModelAttribute
        customer.setId(existente.getId());
        customer.setName(existente.getName());
        customer.setDocumentType(existente.getDocumentType());
        customer.setDocument(existente.getDocument());
        model.addAttribute("accion", "Editar");
        return "customer/form";

    }

    @PostMapping("/save")
    public String guardarCliente(@Valid @ModelAttribute("customer") Customer customer,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes attr) {

        // Validación DNI/RUC según tipo
        if (!bindingResult.hasFieldErrors("document") &&
                !bindingResult.hasFieldErrors("documentType")) {

            if ("DNI".equals(customer.getDocumentType()) &&
                    !customer.getDocument().matches("\\d{8}")) {
                bindingResult.rejectValue("document", "error.document",
                        "DNI debe tener exactamente 8 dígitos numéricos");
            }
            if ("RUC".equals(customer.getDocumentType()) &&
                    !customer.getDocument().matches("\\d{11}")) {
                bindingResult.rejectValue("document", "error.document",
                        "RUC debe tener exactamente 11 dígitos numéricos");
            }

            // Validación documento único
            Customer existente = clienteRepository.findByDocument(customer.getDocument());
            if (existente != null && !existente.getId().equals(customer.getId())) {
                bindingResult.rejectValue("document", "error.document",
                        "Este número de documento ya está registrado");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("accion", customer.getId() == null ? "Crear" : "Editar");
            return "customer/form";
        }

        clienteRepository.save(customer);
        attr.addFlashAttribute("mensaje", "Cliente guardado correctamente");
        return "redirect:/customer";
    }

    @GetMapping("/delete")
    public String eliminarCliente(@RequestParam("id") int id, RedirectAttributes attr) {
        try {
            clienteRepository.deleteById(id);
            attr.addFlashAttribute("mensaje", "Cliente eliminado correctamente");
        } catch (Exception e) {
            attr.addFlashAttribute("error",
                    "No se puede eliminar el cliente porque tiene comprobantes asociados");
        }
        return "redirect:/customer";
    }

}
