package com.restaurant.controller;
import com.restaurant.entity.MenuItem; import com.restaurant.service.MenuItemService; import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
@RestController @RequestMapping("/api/menu-items")
public class MenuItemController { private final MenuItemService service; public MenuItemController(MenuItemService service){this.service=service;}
 @GetMapping public List<MenuItem> all(){return service.all();} @GetMapping("/{id}") public MenuItem get(@PathVariable Long id){return service.get(id);}
 @PostMapping public ResponseEntity<MenuItem> create(@Valid @RequestBody MenuItem value){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value));}
 @PutMapping("/{id}") public MenuItem update(@PathVariable Long id,@Valid @RequestBody MenuItem value){return service.update(id,value);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
