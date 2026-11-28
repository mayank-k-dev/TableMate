package com.restaurant.controller;
import com.restaurant.entity.*; import com.restaurant.service.ReservationService; import java.time.*; import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
@RestController @RequestMapping("/api/reservations")
public class ReservationController {private final ReservationService service; public ReservationController(ReservationService s){service=s;}
 @GetMapping public List<Reservation> all(){return service.all();} @GetMapping("/{id}") public Reservation get(@PathVariable Long id){return service.get(id);}
 @GetMapping("/availability") public List<DiningTable> availability(@RequestParam LocalDate date,@RequestParam LocalTime startTime,@RequestParam LocalTime endTime,@RequestParam Integer guestCount){return service.available(date,startTime,endTime,guestCount);}
 @PostMapping public ResponseEntity<Reservation> create(@Valid @RequestBody Reservation r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @PutMapping("/{id}") public Reservation update(@PathVariable Long id,@Valid @RequestBody Reservation r){return service.update(id,r);}
 @PatchMapping("/{id}/status") public Reservation status(@PathVariable Long id,@RequestParam String status){return service.changeStatus(id,status);}
}
