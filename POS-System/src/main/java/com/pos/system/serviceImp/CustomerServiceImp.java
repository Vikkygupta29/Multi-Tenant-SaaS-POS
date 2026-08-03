package com.pos.system.serviceImp;

import com.pos.system.modal.Customer;
import com.pos.system.repository.CustomerRepository;
import com.pos.system.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImp implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Long id, Customer customer) throws Exception {
        Customer customerToupdate = customerRepository.findById(id).orElseThrow(
                ()-> new Exception("customer not found")
        );

        customerToupdate.setFullName(customer.getFullName());
        customerToupdate.setEmail(customer.getEmail());
        customerToupdate.setPhone(customer.getPhone());

        return customerRepository.save(customerToupdate);
    }

    @Override
    public void deleteCustomer(Long id) throws Exception {
        Customer customer = customerRepository.findById(id).orElseThrow(
                ()-> new Exception("customer not found")
        );
       customerRepository.delete(customer);
    }

    @Override
    public Customer getCustomer(Long id) throws Exception {
        Customer customer = customerRepository.findById(id).orElseThrow(
                ()-> new Exception("customer not found")
        );
        return customer;
    }

    @Override
    public List<Customer> getAllCustomers() throws Exception {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> searchCustomers(String keyword) throws Exception {
        return customerRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                keyword, keyword
        );
    }
}
