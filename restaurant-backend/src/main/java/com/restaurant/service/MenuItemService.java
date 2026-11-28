package com.restaurant.service;
import com.restaurant.entity.MenuItem; import com.restaurant.repository.MenuItemRepository; import java.util.*; import org.springframework.stereotype.Service; import jakarta.persistence.EntityNotFoundException;
@Service public class MenuItemService { private final MenuItemRepository repo; public MenuItemService(MenuItemRepository repo){this.repo=repo;}
 public List<MenuItem> all(){return repo.findAll();} public MenuItem get(Long id){return repo.findById(id).orElseThrow(()->new EntityNotFoundException("MenuItem not found: "+id));}
 public MenuItem create(MenuItem value){return repo.save(value);} public MenuItem update(Long id,MenuItem value){value.setItemId(id); if(!repo.existsById(id))throw new EntityNotFoundException("MenuItem not found: "+id); return repo.save(value);}
 public void delete(Long id){if(!repo.existsById(id))throw new EntityNotFoundException("MenuItem not found: "+id); repo.deleteById(id);}
}
