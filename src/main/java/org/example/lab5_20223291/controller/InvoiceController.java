package org.example.lab5_20223291.controller;

import jakarta.validation.Valid;
import org.example.lab5_20223291.dto.InvoiceForm;
import org.example.lab5_20223291.entity.*;
import org.example.lab5_20223291.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/invoice")
public class InvoiceController {

    @Autowired InvoiceRepository invoiceRepository;
    @Autowired InvoiceDetailRepository invoiceDetailRepository;
    @Autowired ClienteRepository clienteRepository;
    @Autowired ProductRepository productRepository;

    @GetMapping(value = {"", "/"})
    public String listaComprobantes(Model model) {
        model.addAttribute("listaInvoices", invoiceRepository.findAll());
        return "invoice/list";
    }

    @GetMapping("/new")
    public String nuevoComprobante(@ModelAttribute("invoiceForm") InvoiceForm invoiceForm,
                                   Model model) {
        model.addAttribute("listaCustomers", clienteRepository.findAll());
        model.addAttribute("listaProducts", productRepository.findAll());
        return "invoice/form";
    }

    @PostMapping("/save")
    public String guardarComprobante(@Valid @ModelAttribute("invoiceForm") InvoiceForm form,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes attr) {

        // Validamos que tenga al menos un producto con cantidad > 0
        boolean tieneProducto = false;
        if (form.getProductIds() != null && form.getQuantities() != null) {
            for (int i = 0; i < form.getProductIds().size(); i++) {
                if (form.getQuantities().get(i) != null &&
                        form.getQuantities().get(i) > 0) {
                    tieneProducto = true;
                    break;
                }
            }
        }

        if (!tieneProducto) {
            bindingResult.reject("error.invoice",
                    "El comprobante debe tener al menos un producto");
        }

        // Validamos tipo vs tipo de documento del cliente
        if (form.getCustomerId() != null && form.getType() != null
                && !bindingResult.hasFieldErrors("type")
                && !bindingResult.hasFieldErrors("customerId")) {
            Customer customer = clienteRepository.findById(form.getCustomerId()).orElse(null);
            if (customer != null) {
                if ("FACTURA".equals(form.getType()) &&
                        !"RUC".equals(customer.getDocumentType())) {
                    bindingResult.rejectValue("type", "error.type",
                            "Factura solo para clientes con RUC");
                }
                if ("BOLETA".equals(form.getType()) &&
                        !"DNI".equals(customer.getDocumentType())) {
                    bindingResult.rejectValue("type", "error.type",
                            "Boleta solo para clientes con DNI");
                }
            }
        }

        // Validamos stock
        if (form.getProductIds() != null && form.getQuantities() != null) {
            for (int i = 0; i < form.getProductIds().size(); i++) {
                Integer qty = form.getQuantities().get(i);
                if (qty != null && qty > 0) {
                    Product product = productRepository.findById(
                            form.getProductIds().get(i)).orElse(null);
                    if (product != null && qty > product.getStock()) {
                        bindingResult.reject("error.stock",
                                "Stock insuficiente para: " + product.getName());
                    }
                }
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("listaCustomers", clienteRepository.findAll());
            model.addAttribute("listaProducts", productRepository.findAll());
            return "invoice/form";
        }

        // Guardamos Invoice
        Customer customer = clienteRepository.findById(form.getCustomerId()).orElse(null);
        Invoice invoice = new Invoice();
        invoice.setType(form.getType());
        invoice.setDate(form.getDate());
        invoice.setCustomer(customer);
        invoiceRepository.save(invoice);

        // Guardamos detalles y actualizamos stock
        for (int i = 0; i < form.getProductIds().size(); i++) {

            Integer qty = form.getQuantities().get(i);
            if (qty != null && qty > 0) {
                Product product = productRepository.findById(
                        form.getProductIds().get(i)).orElse(null);
                if (product != null) {
                    InvoiceDetail detail = new InvoiceDetail();
                    detail.setInvoice(invoice);
                    detail.setProduct(product);
                    detail.setQuantity(qty);
                    detail.setPrice(product.getPrice());
                    detail.setSubtotal(qty * product.getPrice());
                    invoiceDetailRepository.save(detail);

                    // Actualizamos stock
                    product.setStock(product.getStock() - qty);
                    productRepository.save(product);
                }
            }

        }

        attr.addFlashAttribute("mensaje", "Comprobante emitido correctamente");
        return "redirect:/invoice";
    }

}