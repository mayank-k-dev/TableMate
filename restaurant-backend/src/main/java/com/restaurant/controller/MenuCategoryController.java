package com.restaurant.controller;
import com.restaurant.entity.MenuCategory; import com.restaurant.service.MenuCategoryService; import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
@RestController @RequestMapping("/api/menu-categories")
public class MenuCategoryController { private final MenuCategoryService service; public MenuCategoryController(MenuCategoryService service){this.service=service;}
 @GetMapping public List<MenuCategory> all(){return service.all();} @GetMapping("/{id}") public MenuCategory get(@PathVariable Long id){return service.get(id);}
 @PostMapping public ResponseEntity<MenuCategory> create(@Valid @RequestBody MenuCategory value){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(value));}
 @PutMapping("/{id}") public MenuCategory update(@PathVariable Long id,@Valid @RequestBody MenuCategory value){return service.update(id,value);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
