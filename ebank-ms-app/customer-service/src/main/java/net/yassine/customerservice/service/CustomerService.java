package net.yassine.customerservice.service;

import net.yassine.customerservice.entities.Customer;
import net.yassine.customerservice.repository.CustomerRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private CustomerRepository customerRepository ;

    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    @McpTool(description = "Get All custoemrs")
    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }

    @McpTool(description = "find a customer by id")
    public Customer findCustomerById(@McpToolParam(description = "the customer id") Long id){
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Not Found"));
    }

    @McpTool(description = "save a new customer")
    public Customer saveCustomer(@McpToolParam(description = "The customer to save(name,email)") Customer customer){
        return customerRepository.save(customer);
    }
}
