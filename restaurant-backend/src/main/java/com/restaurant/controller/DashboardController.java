package com.restaurant.controller;

import com.restaurant.dto.ReservationAnalyticsResponse;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.MenuItemRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.service.DashboardAnalyticsService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final ReservationRepository reservations;
  private final DiningTableRepository tables;
  private final CustomerRepository customers;
  private final MenuItemRepository items;
  private final DashboardAnalyticsService analyticsService;

  public DashboardController(
      ReservationRepository reservations,
      DiningTableRepository tables,
      CustomerRepository customers,
      MenuItemRepository items,
      DashboardAnalyticsService analyticsService
  ) {
    this.reservations = reservations;
    this.tables = tables;
    this.customers = customers;
    this.items = items;
    this.analyticsService = analyticsService;
  }

  @GetMapping("/summary")
  public Map<String, Object> summary() {
    Map<String, Object> summary = new LinkedHashMap<>();
    summary.put(
        "todayReservations",
        reservations.countByReservationDateAndStatusIn(
            LocalDate.now(),
            List.of("CONFIRMED", "CHECKED_IN", "COMPLETED")
        )
    );
    summary.put("totalTables", tables.count());
    summary.put(
        "activeTables",
        tables.findAll().stream()
            .filter(t -> "ACTIVE".equalsIgnoreCase(t.getTableStatus()))
            .count()
    );
    summary.put("totalCustomers", customers.count());
    summary.put("totalMenuItems", items.count());
    return summary;
  }

  /**
   * Returns aggregated reservation analytics for the dashboard charts from live MySQL data.
   */
  @GetMapping("/analytics")
  public ReservationAnalyticsResponse analytics(
      @RequestParam(required = false, defaultValue = "ALL") String range,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
  ) {
    return analyticsService.getAnalytics(range, startDate, endDate);
  }
}
