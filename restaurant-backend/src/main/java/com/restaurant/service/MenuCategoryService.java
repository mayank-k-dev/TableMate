package com.restaurant.service;
import com.restaurant.entity.MenuCategory; import com.restaurant.repository.MenuCategoryRepository; import java.util.*; import org.springframework.stereotype.Service; import jakarta.persistence.EntityNotFoundException;
@Service public class MenuCategoryService { private final MenuCategoryRepository repo; public MenuCategoryService(MenuCategoryRepository repo){this.repo=repo;}
 public List<MenuCategory> all(){return repo.findAll();} public MenuCategory get(Long id){return repo.findById(id).orElseThrow(()->new EntityNotFoundException("MenuCategory not found: "+id));}
 public MenuCategory create(MenuCategory value){return repo.save(value);} public MenuCategory update(Long id,MenuCategory value){value.setCategoryId(id); if(!repo.existsById(id))throw new EntityNotFoundException("MenuCategory not found: "+id); return repo.save(value);}
 public void delete(Long id){if(!repo.existsById(id))throw new EntityNotFoundException("MenuCategory not found: "+id); repo.deleteById(id);}
}
