package com.example.retailorder.service;

import com.example.retailorder.exception.DuplicateResourceException;
import com.example.retailorder.exception.ResourceNotFoundException;
import com.example.retailorder.model.Customer;
import com.example.retailorder.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    // Constructor-based dependency injection
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    public Customer searchByEmail(String email) {
        return customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
    }

    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmailIgnoreCase(customer.getEmail())) {
            throw new DuplicateResourceException("Customer", "email", customer.getEmail());
        }
        if (customerRepository.existsByCustomerCode(customer.getCustomerCode())) {
            throw new DuplicateResourceException("Customer", "customerCode", customer.getCustomerCode());
        }
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = getCustomerById(id);
        customer.setFirstName(customerDetails.getFirstName());
        customer.setLastName(customerDetails.getLastName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());
        customer.setCity(customerDetails.getCity());
        customer.setState(customerDetails.getState());
        customer.setPincode(customerDetails.getPincode());
        if (customerDetails.getIsActive() != null) {
            customer.setIsActive(customerDetails.getIsActive());
        }
        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customer.setIsActive(false);
        customerRepository.save(customer);
    }
}
