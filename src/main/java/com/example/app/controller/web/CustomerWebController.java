package com.example.app.controller.web;

import com.example.app.dto.CustomerDTO;
import com.example.app.service.CustomerService;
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
@RequestMapping("/customers")
public class CustomerWebController {

    private final CustomerService customerService;

    public CustomerWebController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String listCustomers(Model model) {
        List<CustomerDTO> customers = customerService.findAll();
        model.addAttribute("customers", customers);
        model.addAttribute("mode", "idle");
        return "customers/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("customer", new CustomerDTO());
        model.addAttribute("mode", "add");
        return "customers/form";
    }

    @PostMapping("/add")
    public String addCustomer(@Valid @ModelAttribute("customer") CustomerDTO customerDTO,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "add");
            return "customers/form";
        }
        try {
            if (customerService.existsById(customerDTO.getId())) {
                model.addAttribute("error", "Customer with ID " + customerDTO.getId() + " already exists");
                model.addAttribute("mode", "add");
                return "customers/form";
            }
            customerService.save(customerDTO);
            redirectAttributes.addFlashAttribute("success", "Customer added successfully");
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("mode", "add");
            return "customers/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<CustomerDTO> customerOpt = customerService.findById(id);
        if (!customerOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Customer not found");
            return "redirect:/customers";
        }
        model.addAttribute("customer", customerOpt.get());
        model.addAttribute("mode", "edit");
        return "customers/form";
    }

    @PostMapping("/edit/{id}")
    public String updateCustomer(@PathVariable Long id,
                                 @Valid @ModelAttribute("customer") CustomerDTO customerDTO,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "customers/form";
        }
        try {
            customerService.update(id, customerDTO);
            redirectAttributes.addFlashAttribute("success", "Customer updated successfully");
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("mode", "edit");
            return "customers/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String showDeleteConfirm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<CustomerDTO> customerOpt = customerService.findById(id);
        if (!customerOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Customer not found");
            return "redirect:/customers";
        }
        model.addAttribute("customer", customerOpt.get());
        model.addAttribute("mode", "delete");
        return "customers/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Customer deleted successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customers";
    }

    @GetMapping("/lookup")
    public String lookupCustomer(@RequestParam(required = false) Long id, Model model) {
        if (id != null) {
            Optional<CustomerDTO> customerOpt = customerService.findById(id);
            if (customerOpt.isPresent()) {
                model.addAttribute("customer", customerOpt.get());
            } else {
                model.addAttribute("error", "Customer not found with ID: " + id);
            }
        }
        model.addAttribute("customers", customerService.findAllForLookup());
        return "customers/lookup";
    }
}