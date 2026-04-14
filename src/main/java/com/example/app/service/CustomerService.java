package com.example.app.service;

import com.example.app.dto.CustomerDTO;
import com.example.app.dto.LookupDTO;
import com.example.app.entity.Customer;
import com.example.app.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerDTO> findAll() {
        List<Customer> customers = customerRepository.findAll();
        List<CustomerDTO> dtos = new ArrayList<>();
        for (Customer customer : customers) {
            dtos.add(toDTO(customer));
        }
        return dtos;
    }

    public Optional<CustomerDTO> findById(Long id) {
        return customerRepository.findById(id).map(this::toDTO);
    }

    public CustomerDTO save(CustomerDTO dto) {
        validateCustomer(dto);
        Customer customer = toEntity(dto);
        Customer saved = customerRepository.save(customer);
        return toDTO(saved);
    }

    public CustomerDTO update(Long id, CustomerDTO dto) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found with ID: " + id);
        }
        validateCustomer(dto);
        dto.setId(id);
        Customer customer = toEntity(dto);
        Customer saved = customerRepository.save(customer);
        return toDTO(saved);
    }

    public void delete(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found with ID: " + id);
        }
        customerRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return customerRepository.existsById(id);
    }

    public List<LookupDTO> findAllForLookup() {
        List<Object[]> results = customerRepository.findAllForLookup();
        List<LookupDTO> lookups = new ArrayList<>();
        for (Object[] row : results) {
            lookups.add(new LookupDTO((Long) row[0], (String) row[1]));
        }
        return lookups;
    }

    private void validateCustomer(CustomerDTO dto) {
        if (dto.getId() == null || dto.getId() <= 0) {
            throw new IllegalArgumentException("ID must be a positive number");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (dto.getAddressLine1() == null || dto.getAddressLine1().trim().isEmpty()) {
            throw new IllegalArgumentException("Address Line 1 is required");
        }
        if (dto.getAddressLine2() == null || dto.getAddressLine2().trim().isEmpty()) {
            throw new IllegalArgumentException("Address Line 2 is required");
        }
        if (dto.getPincode() == null || dto.getPincode() <= 0) {
            throw new IllegalArgumentException("Pincode must be a positive number");
        }
        if (dto.getPhone() == null || dto.getPhone() <= 0) {
            throw new IllegalArgumentException("Phone must be a positive number");
        }
    }

    private CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getName(),
                customer.getAddressLine1(),
                customer.getAddressLine2(),
                customer.getPincode(),
                customer.getPhone()
        );
    }

    private Customer toEntity(CustomerDTO dto) {
        return new Customer(
                dto.getId(),
                dto.getName(),
                dto.getAddressLine1(),
                dto.getAddressLine2(),
                dto.getPincode(),
                dto.getPhone()
        );
    }
}