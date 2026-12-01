package net.yassine.customerservice.controllers;

import net.yassine.customerservice.entities.Customer;
import org.springframework.web.bind.annotation.*;
import net.yassine.customerservice.service.CustomerService;

import java.util.List;

@RestController
public class CustomerResController {
    private CustomerService customerService;

    public CustomerResController(CustomerService customerService){
        this.customerService = customerService;
    }
    @GetMapping("/customers")
    public List<Customer> getAllCustomers(){
        return customerService.getAllCustomers();
    }
    @GetMapping("/customers/{id}")
    public Customer findCustomerById(@PathVariable Long id){
        return customerService.findCustomerById(id);
    }

    @PostMapping("/customers")
    public Customer saveCustomer(@RequestBody Customer customer){
        return customerService.saveCustomer(customer);
    }
}
