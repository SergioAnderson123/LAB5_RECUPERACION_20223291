package org.example.lab5_20223291.controller;

import jakarta.validation.Valid;
import org.example.lab5_20223291.entity.Product;
import org.example.lab5_20223291.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    ProductRepository productRepository;

    @GetMapping(value = {"", "/"})
    public String listaProductos(Model model) {
        model.addAttribute("listaProductos", productRepository.findAll());
        return "product/list";
    }

    @GetMapping("/new")
    public String nuevoProducto(@ModelAttribute("product") Product product, Model model) {
        model.addAttribute("accion", "Crear");
        return "product/form";
    }

    @GetMapping("/edit")
    public String editarProducto(@RequestParam("id") int id,
                                 @ModelAttribute("product") Product product,
                                 Model model) {
        Product existente = productRepository.findById(id).orElse(null);
        if (existente == null) return "redirect:/product";
        product.setId(existente.getId());
        product.setName(existente.getName());
        product.setPrice(existente.getPrice());
        product.setStock(existente.getStock());
        model.addAttribute("accion", "Editar");
        return "product/form";
    }

    @PostMapping("/save")
    public String guardarProducto(@Valid @ModelAttribute("product") Product product,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes attr) {

        // Validamos nombre duplicado
        if (!bindingResult.hasFieldErrors("name")) {
            Product existente = productRepository.findByName(product.getName());
            if (existente != null && !existente.getId().equals(product.getId())) {
                bindingResult.rejectValue("name", "error.name",
                        "Ya existe un producto con ese nombre");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("accion", product.getId() == null ? "Crear" : "Editar");
            return "product/form";
        }

        productRepository.save(product);
        attr.addFlashAttribute("mensaje", "Producto guardado correctamente");
        return "redirect:/product";
    }

    @GetMapping("/delete")
    public String eliminarProducto(@RequestParam("id") int id, RedirectAttributes attr) {
        productRepository.deleteById(id);
        attr.addFlashAttribute("mensaje", "Producto eliminado correctamente");
        return "redirect:/product";
    }

}