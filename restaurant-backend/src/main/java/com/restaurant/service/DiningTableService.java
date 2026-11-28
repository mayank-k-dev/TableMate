package com.restaurant.service;
import com.restaurant.entity.DiningTable; import com.restaurant.repository.DiningTableRepository; import java.util.*; import org.springframework.stereotype.Service; import jakarta.persistence.EntityNotFoundException;
@Service public class DiningTableService { private final DiningTableRepository repo; public DiningTableService(DiningTableRepository repo){this.repo=repo;}
 public List<DiningTable> all(){return repo.findAll();} public DiningTable get(Long id){return repo.findById(id).orElseThrow(()->new EntityNotFoundException("DiningTable not found: "+id));}
 public DiningTable create(DiningTable value){return repo.save(value);} public DiningTable update(Long id,DiningTable value){value.setTableId(id); if(!repo.existsById(id))throw new EntityNotFoundException("DiningTable not found: "+id); return repo.save(value);}
 public void delete(Long id){if(!repo.existsById(id))throw new EntityNotFoundException("DiningTable not found: "+id); repo.deleteById(id);}
}
