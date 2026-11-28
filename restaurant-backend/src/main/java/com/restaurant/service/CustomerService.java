package com.restaurant.service;
import com.restaurant.entity.Customer; import com.restaurant.repository.CustomerRepository; import java.util.*; import org.springframework.stereotype.Service; import jakarta.persistence.EntityNotFoundException;
@Service public class CustomerService { private final CustomerRepository repo; public CustomerService(CustomerRepository repo){this.repo=repo;}
 public List<Customer> all(){return repo.findAll();} public Customer get(Long id){return repo.findById(id).orElseThrow(()->new EntityNotFoundException("Customer not found: "+id));}
 public Customer create(Customer value){return repo.save(value);} public Customer update(Long id,Customer value){value.setCustomerId(id); if(!repo.existsById(id))throw new EntityNotFoundException("Customer not found: "+id); return repo.save(value);}
 public void delete(Long id){if(!repo.existsById(id))throw new EntityNotFoundException("Customer not found: "+id); repo.deleteById(id);}
}
