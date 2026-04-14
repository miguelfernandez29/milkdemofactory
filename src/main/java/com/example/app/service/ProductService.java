package com.example.app.service;

import com.example.app.dto.LookupDTO;
import com.example.app.dto.ProductDTO;
import com.example.app.entity.Product;
import com.example.app.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> findAll() {
        List<Product> products = productRepository.findAll();
        List<ProductDTO> dtos = new ArrayList<>();
        for (Product product : products) {
            dtos.add(toDTO(product));
        }
        return dtos;
    }

    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id).map(this::toDTO);
    }

    public ProductDTO save(ProductDTO dto) {
        validateProduct(dto);
        Product product = toEntity(dto);
        Product saved = productRepository.save(product);
        return toDTO(saved);
    }

    public ProductDTO update(Long id, ProductDTO dto) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        validateProduct(dto);
        dto.setId(id);
        Product product = toEntity(dto);
        Product saved = productRepository.save(product);
        return toDTO(saved);
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }

    public List<LookupDTO> findAllForLookup() {
        List<Object[]> results = productRepository.findAllForLookup();
        List<LookupDTO> lookups = new ArrayList<>();
        for (Object[] row : results) {
            lookups.add(new LookupDTO((Long) row[0], (String) row[1]));
        }
        return lookups;
    }

    public BigDecimal getPriceById(Long productId) {
        BigDecimal price = productRepository.findPriceById(productId);
        if (price == null) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
        return price;
    }

    private void validateProduct(ProductDTO dto) {
        if (dto.getId() == null || dto.getId() <= 0) {
            throw new IllegalArgumentException("ID must be a positive number");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be a positive number");
        }
    }

    private ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }

    private Product toEntity(ProductDTO dto) {
        return new Product(
                dto.getId(),
                dto.getName(),
                dto.getDescription(),
                dto.getPrice()
        );
    }
}