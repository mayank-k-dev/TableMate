package com.restaurant.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.restaurant.dto.ReservationAnalyticsResponse;
import com.restaurant.dto.ReservationAnalyticsResponse.AnalyticsSummary;
import com.restaurant.dto.ReservationAnalyticsResponse.DailyReservationPoint;
import com.restaurant.dto.ReservationAnalyticsResponse.GuestCountBucket;
import com.restaurant.dto.ReservationAnalyticsResponse.MonthlyTrendPoint;
import com.restaurant.dto.ReservationAnalyticsResponse.StatusDistributionItem;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.MenuItemRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.service.DashboardAnalyticsService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ReservationRepository reservations;

  @MockitoBean
  private DiningTableRepository tables;

  @MockitoBean
  private CustomerRepository customers;

  @MockitoBean
  private MenuItemRepository items;

  @MockitoBean
  private DashboardAnalyticsService analyticsService;

  @Test
  void summary_returnsExistingSummaryMetrics() throws Exception {
    when(reservations.countByReservationDateAndStatusIn(
        LocalDate.now(), List.of("CONFIRMED", "CHECKED_IN", "COMPLETED")
    )).thenReturn(5L);
    when(tables.count()).thenReturn(8L);
    when(tables.findAll()).thenReturn(List.of());
    when(customers.count()).thenReturn(12L);
    when(items.count()).thenReturn(20L);

    mockMvc.perform(get("/api/dashboard/summary"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.todayReservations").value(5))
        .andExpect(jsonPath("$.totalTables").value(8))
        .andExpect(jsonPath("$.totalCustomers").value(12))
        .andExpect(jsonPath("$.totalMenuItems").value(20));
  }

  @Test
  void analytics_returnsChartDatasetsFromService() throws Exception {
    ReservationAnalyticsResponse payload = new ReservationAnalyticsResponse(
        "ALL",
        null,
        null,
        new AnalyticsSummary(10, 34, 3.4, 6, 30.0, 10.0),
        List.of(new DailyReservationPoint("2026-12-17", "17 Dec", 4)),
        List.of(
            new StatusDistributionItem("CONFIRMED", "Confirmed", 4, 40.0),
            new StatusDistributionItem("CHECKED_IN", "Checked-in", 2, 20.0),
            new StatusDistributionItem("CANCELLED", "Cancelled", 1, 10.0),
            new StatusDistributionItem("COMPLETED", "Completed", 3, 30.0)
        ),
        List.of(new MonthlyTrendPoint("2026-12", "Dec 2026", 10)),
        List.of(
            new GuestCountBucket("1-2", "1–2 guests", 4),
            new GuestCountBucket("3-4", "3–4 guests", 3),
            new GuestCountBucket("5-6", "5–6 guests", 2),
            new GuestCountBucket("7+", "7+ guests", 1)
        )
    );
    when(analyticsService.getAnalytics("ALL", null, null)).thenReturn(payload);

    mockMvc.perform(get("/api/dashboard/analytics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.range").value("ALL"))
        .andExpect(jsonPath("$.summary.totalReservations").value(10))
        .andExpect(jsonPath("$.dailyCounts[0].count").value(4))
        .andExpect(jsonPath("$.statusDistribution[0].label").value("Confirmed"))
        .andExpect(jsonPath("$.monthlyTrends[0].label").value("Dec 2026"))
        .andExpect(jsonPath("$.guestCountDistribution[3].bucket").value("7+"));
  }

  @Test
  void analytics_invalidRange_returnsBadRequest() throws Exception {
    when(analyticsService.getAnalytics("BAD_RANGE", null, null))
        .thenThrow(new IllegalArgumentException("Invalid range."));

    mockMvc.perform(get("/api/dashboard/analytics").param("range", "BAD_RANGE"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Invalid range."));
  }
}
