package com.example.app.controller.web;

import com.example.app.dto.TransactionDTO;
import com.example.app.service.CustomerService;
import com.example.app.service.ProductService;
import com.example.app.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/transactions")
public class TransactionWebController {

    private final TransactionService transactionService;
    private final CustomerService customerService;
    private final ProductService productService;

    public TransactionWebController(TransactionService transactionService,
                                    CustomerService customerService,
                                    ProductService productService) {
        this.transactionService = transactionService;
        this.customerService = customerService;
        this.productService = productService;
    }

    @GetMapping
    public String listTransactions(Model model) {
        List<TransactionDTO> transactions = transactionService.findAll();
        model.addAttribute("transactions", transactions);
        model.addAttribute("mode", "idle");
        return "transactions/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        TransactionDTO transaction = new TransactionDTO();
        transaction.setTransactionDate(LocalDate.now());
        model.addAttribute("transaction", transaction);
        model.addAttribute("customers", customerService.findAllForLookup());
        model.addAttribute("products", productService.findAllForLookup());
        model.addAttribute("mode", "add");
        return "transactions/form";
    }

    @PostMapping("/add")
    public String addTransaction(@Valid @ModelAttribute("transaction") TransactionDTO transactionDTO,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("customers", customerService.findAllForLookup());
            model.addAttribute("products", productService.findAllForLookup());
            model.addAttribute("mode", "add");
            return "transactions/form";
        }
        try {
            if (transactionDTO.getId() != null && transactionDTO.getId() > 0 && transactionService.existsById(transactionDTO.getId())) {
                model.addAttribute("error", "Transaction with ID " + transactionDTO.getId() + " already exists");
                model.addAttribute("customers", customerService.findAllForLookup());
                model.addAttribute("products", productService.findAllForLookup());
                model.addAttribute("mode", "add");
                return "transactions/form";
            }
            transactionService.save(transactionDTO);
            redirectAttributes.addFlashAttribute("success", "Transaction added successfully");
            return "redirect:/transactions";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("customers", customerService.findAllForLookup());
            model.addAttribute("products", productService.findAllForLookup());
            model.addAttribute("mode", "add");
            return "transactions/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TransactionDTO> transactionOpt = transactionService.findById(id);
        if (!transactionOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Transaction not found");
            return "redirect:/transactions";
        }
        model.addAttribute("transaction", transactionOpt.get());
        model.addAttribute("customers", customerService.findAllForLookup());
        model.addAttribute("products", productService.findAllForLookup());
        model.addAttribute("mode", "edit");
        return "transactions/form";
    }

    @PostMapping("/edit/{id}")
    public String updateTransaction(@PathVariable Long id,
                                    @Valid @ModelAttribute("transaction") TransactionDTO transactionDTO,
                                    BindingResult result,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("customers", customerService.findAllForLookup());
            model.addAttribute("products", productService.findAllForLookup());
            model.addAttribute("mode", "edit");
            return "transactions/form";
        }
        try {
            transactionService.update(id, transactionDTO);
            redirectAttributes.addFlashAttribute("success", "Transaction updated successfully");
            return "redirect:/transactions";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("customers", customerService.findAllForLookup());
            model.addAttribute("products", productService.findAllForLookup());
            model.addAttribute("mode", "edit");
            return "transactions/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String showDeleteConfirm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TransactionDTO> transactionOpt = transactionService.findById(id);
        if (!transactionOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Transaction not found");
            return "redirect:/transactions";
        }
        model.addAttribute("transaction", transactionOpt.get());
        model.addAttribute("customers", customerService.findAllForLookup());
        model.addAttribute("products", productService.findAllForLookup());
        model.addAttribute("mode", "delete");
        return "transactions/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteTransaction(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Transaction deleted successfully");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/transactions";
    }
}