package com.restaurant.controller;
import com.restaurant.entity.Customer; import com.restaurant.service.CustomerService; import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
@RestController @RequestMapping("/api/customers")
public class CustomerController { private final CustomerService service; public CustomerController(CustomerService service){this.service=service;}
 @GetMapping public List<Customer> all(){return service.all();} @GetMapping("/{id}") public Customer get(@PathVariable Long id){return service.get(id);}
 @PostMapping public ResponseEntity<Customer> create(@Valid @RequestBody Customer value){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value));}
 @PutMapping("/{id}") public Customer update(@PathVariable Long id,@Valid @RequestBody Customer value){return service.update(id,value);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
