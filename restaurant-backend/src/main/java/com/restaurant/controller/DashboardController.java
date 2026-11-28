package com.restaurant.controller;
import com.restaurant.repository.*; import java.time.LocalDate; import java.util.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/dashboard") public class DashboardController {
 private final ReservationRepository reservations; private final DiningTableRepository tables; private final CustomerRepository customers; private final MenuItemRepository items;
 public DashboardController(ReservationRepository r,DiningTableRepository t,CustomerRepository c,MenuItemRepository i){reservations=r;tables=t;customers=c;items=i;}
 @GetMapping("/summary") public Map<String,Object> summary(){Map<String,Object> m=new LinkedHashMap<>();m.put("todayReservations",reservations.countByReservationDateAndStatusIn(LocalDate.now(),List.of("CONFIRMED","CHECKED_IN","COMPLETED")));m.put("totalTables",tables.count());m.put("activeTables",tables.findAll().stream().filter(t->"ACTIVE".equalsIgnoreCase(t.getTableStatus())).count());m.put("totalCustomers",customers.count());m.put("totalMenuItems",items.count());return m;}
}
