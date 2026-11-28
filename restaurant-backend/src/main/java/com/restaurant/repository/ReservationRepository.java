package com.restaurant.repository;
import com.restaurant.entity.Reservation; import java.time.LocalDate; import java.time.LocalTime; import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface ReservationRepository extends JpaRepository<Reservation,Long> {
 List<Reservation> findByReservationDateAndDiningTable_TableId(LocalDate date, Long tableId);
 long countByReservationDateAndStatusIn(LocalDate date, List<String> statuses);
}
