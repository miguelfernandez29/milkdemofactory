package com.example.app.service;

import com.example.app.dto.TransactionDTO;
import com.example.app.entity.Transaction;
import com.example.app.repository.CustomerRepository;
import com.example.app.repository.ProductRepository;
import com.example.app.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              CustomerRepository customerRepository,
                              ProductRepository productRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<TransactionDTO> findAll() {
        List<Transaction> transactions = transactionRepository.findAllWithDetails();
        List<TransactionDTO> dtos = new ArrayList<>();
        for (Transaction transaction : transactions) {
            dtos.add(toDTO(transaction));
        }
        return dtos;
    }

    public Optional<TransactionDTO> findById(Long id) {
        return transactionRepository.findById(id).map(this::toDTO);
    }

    public TransactionDTO save(TransactionDTO dto) {
        validateTransaction(dto);
        calculatePrice(dto);
        setDefaultTransactionDate(dto);
        Transaction transaction = toEntity(dto);
        Transaction saved = transactionRepository.save(transaction);
        return toDTO(saved);
    }

    public TransactionDTO update(Long id, TransactionDTO dto) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction not found with ID: " + id);
        }
        validateTransaction(dto);
        calculatePrice(dto);
        dto.setId(id);
        Transaction transaction = toEntity(dto);
        Transaction saved = transactionRepository.save(transaction);
        return toDTO(saved);
    }

    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction not found with ID: " + id);
        }
        transactionRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return transactionRepository.existsById(id);
    }

    public BigDecimal calculatePriceForProduct(Long productId, Integer quantity) {
        BigDecimal productPrice = productRepository.findPriceById(productId);
        if (productPrice == null) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
        return productPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private void validateTransaction(TransactionDTO dto) {
        if (dto.getId() == null || dto.getId() < 0) {
            throw new IllegalArgumentException("ID must be a non-negative number");
        }
        if (dto.getCustomerId() == null || dto.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Customer ID must be a positive number");
        }
        if (!customerRepository.existsById(dto.getCustomerId())) {
            throw new IllegalArgumentException("Customer not found with ID: " + dto.getCustomerId());
        }
        if (dto.getProductId() == null || dto.getProductId() <= 0) {
            throw new IllegalArgumentException("Product ID must be a positive number");
        }
        if (!productRepository.existsById(dto.getProductId())) {
            throw new IllegalArgumentException("Product not found with ID: " + dto.getProductId());
        }
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number");
        }
    }

    private void calculatePrice(TransactionDTO dto) {
        BigDecimal productPrice = productRepository.findPriceById(dto.getProductId());
        if (productPrice != null && dto.getQuantity() != null) {
            dto.setPrice(productPrice.multiply(BigDecimal.valueOf(dto.getQuantity())));
        }
    }

    private void setDefaultTransactionDate(TransactionDTO dto) {
        if (dto.getTransactionDate() == null) {
            dto.setTransactionDate(LocalDate.now());
        }
    }

    private TransactionDTO toDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setCustomerId(transaction.getCustomerId());
        dto.setProductId(transaction.getProductId());
        dto.setQuantity(transaction.getQuantity());
        dto.setPrice(transaction.getPrice());
        dto.setTransactionDate(transaction.getTransactionDate());
        if (transaction.getCustomer() != null) {
            dto.setCustomerName(transaction.getCustomer().getName());
        }
        if (transaction.getProduct() != null) {
            dto.setProductName(transaction.getProduct().getName());
        }
        return dto;
    }

    private Transaction toEntity(TransactionDTO dto) {
        return new Transaction(
                dto.getId(),
                dto.getCustomerId(),
                dto.getProductId(),
                dto.getQuantity(),
                dto.getPrice(),
                dto.getTransactionDate()
        );
    }
}