package com.restaurant.controller;
import com.restaurant.entity.DiningTable; import com.restaurant.service.DiningTableService; import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
@RestController @RequestMapping("/api/dining-tables")
public class DiningTableController { private final DiningTableService service; public DiningTableController(DiningTableService service){this.service=service;}
 @GetMapping public List<DiningTable> all(){return service.all();} @GetMapping("/{id}") public DiningTable get(@PathVariable Long id){return service.get(id);}
 @PostMapping public ResponseEntity<DiningTable> create(@Valid @RequestBody DiningTable value){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value));}
 @PutMapping("/{id}") public DiningTable update(@PathVariable Long id,@Valid @RequestBody DiningTable value){return service.update(id,value);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
