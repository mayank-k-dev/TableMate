package com.restaurant.repository;
import com.restaurant.entity.DiningTable; import org.springframework.data.jpa.repository.JpaRepository;
public interface DiningTableRepository extends JpaRepository<DiningTable,Long> {
}
