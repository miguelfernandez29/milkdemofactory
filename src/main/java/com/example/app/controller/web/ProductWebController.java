package com.example.app.controller.web;

import com.example.app.dto.ProductDTO;
import com.example.app.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/products")
public class ProductWebController {

    private final ProductService productService;

    public ProductWebController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(Model model) {
        List<ProductDTO> products = productService.findAll();
        model.addAttribute("products", products);
        model.addAttribute("mode", "idle");
        return "products/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new ProductDTO());
        model.addAttribute("mode", "add");
        return "products/form";
    }

    @PostMapping("/add")
    public String addProduct(@Valid @ModelAttribute("product") ProductDTO productDTO,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "add");
            return "products/form";
        }
        try {
            if (productService.existsById(productDTO.getId())) {
                model.addAttribute("error", "Product with ID " + productDTO.getId() + " already exists");
                model.addAttribute("mode", "add");
                return "products/form";
            }
            productService.save(productDTO);
            redirectAttributes.addFlashAttribute("success", "Product added successfully");
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("mode", "add");
            return "products/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<ProductDTO> productOpt = productService.findById(id);
        if (!productOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Product not found");
            return "redirect:/products";
        }
        model.addAttribute("product", productOpt.get());
        model.addAttribute("mode", "edit");
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("product") ProductDTO productDTO,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "products/form";
        }
        try {
            productService.update(id, productDTO);
            redirectAttributes.addFlashAttribute("success", "Product updated successfully");
            return "redirect:/products";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String showDeleteConfirm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<ProductDTO> productOpt = productService.findById(id);
        if (!productOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Product not found");
            return "redirect:/products";
        }
        model.addAttribute("product", productOpt.get());
        model.addAttribute("mode", "delete");
        return "products/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Product deleted successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/products";
    }

    @GetMapping("/lookup")
    public String lookupProduct(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            Optional<ProductDTO> productOpt = productService.findById(id);
            if (productOpt.isPresent()) {
                model.addAttribute("product", productOpt.get());
            } else {
                model.addAttribute("error", "Product not found with ID: " + id);
            }
        }
        model.addAttribute("products", productService.findAllForLookup());
        return "products/lookup";
    }
}