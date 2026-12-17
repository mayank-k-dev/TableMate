package com.restaurant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.restaurant.dto.ReservationAnalyticsResponse;
import com.restaurant.repository.ReservationRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardAnalyticsServiceTest {

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-12-17T10:00:00Z"), ZoneOffset.UTC);

  @Mock
  private ReservationRepository reservations;

  private DashboardAnalyticsService service;

  @BeforeEach
  void setUp() {
    service = new DashboardAnalyticsService(reservations, FIXED_CLOCK);
  }

  @Test
  void getAnalytics_emptyDatabase_returnsZeroedBucketsAndStatuses() {
    when(reservations.findDailyReservationCounts()).thenReturn(List.of());
    when(reservations.findReservationStatusCounts()).thenReturn(List.of());
    when(reservations.findMonthlyReservationCounts()).thenReturn(List.of());
    when(reservations.findGuestCountDistribution()).thenReturn(List.of());

    ReservationAnalyticsResponse result = service.getAnalytics("ALL", null, null);

    assertThat(result.range()).isEqualTo("ALL");
    assertThat(result.summary().totalReservations()).isZero();
    assertThat(result.summary().totalGuests()).isZero();
    assertThat(result.summary().averagePartySize()).isZero();
    assertThat(result.dailyCounts()).isEmpty();
    assertThat(result.monthlyTrends()).isEmpty();
    assertThat(result.statusDistribution())
        .extracting(ReservationAnalyticsResponse.StatusDistributionItem::label)
        .containsExactly("Confirmed", "Checked-in", "Cancelled", "Completed");
    assertThat(result.statusDistribution())
        .allMatch(item -> item.count() == 0 && item.percentage() == 0.0);
    assertThat(result.guestCountDistribution())
        .extracting(ReservationAnalyticsResponse.GuestCountBucket::label)
        .containsExactly("1–2 guests", "3–4 guests", "5–6 guests", "7+ guests");
    assertThat(result.guestCountDistribution()).allMatch(b -> b.count() == 0);
  }

  @Test
  void getAnalytics_withPersistedAggregates_buildsAllFourChartsAndFillsGaps() {
    when(reservations.findDailyReservationCounts()).thenReturn(List.of(
        new Object[]{LocalDate.of(2026, 12, 15), 2L},
        new Object[]{LocalDate.of(2026, 12, 17), 4L}
    ));
    when(reservations.findReservationStatusCounts()).thenReturn(List.of(
        new Object[]{"CONFIRMED", 3L},
        new Object[]{"Checked-in", 1L},
        new Object[]{"CANCELED", 1L},
        new Object[]{"COMPLETED", 1L}
    ));
    when(reservations.findMonthlyReservationCounts()).thenReturn(List.of(
        new Object[]{2026, 10, 2L},
        new Object[]{2026, 12, 4L}
    ));
    when(reservations.findGuestCountDistribution()).thenReturn(List.of(
        new Object[]{1, 1L},
        new Object[]{2, 1L},
        new Object[]{4, 2L},
        new Object[]{5, 1L},
        new Object[]{8, 1L}
    ));

    ReservationAnalyticsResponse result = service.getAnalytics(null, null, null);

    assertThat(result.range()).isEqualTo("ALL");
    assertThat(result.summary().totalReservations()).isEqualTo(6L);
    assertThat(result.summary().totalGuests()).isEqualTo(24L);
    assertThat(result.summary().averagePartySize()).isEqualTo(4.0);
    assertThat(result.summary().activeReservations()).isEqualTo(4L);
    assertThat(result.summary().completionRate()).isEqualTo(16.7);
    assertThat(result.summary().cancellationRate()).isEqualTo(16.7);

    assertThat(result.dailyCounts())
        .extracting(
            ReservationAnalyticsResponse.DailyReservationPoint::date,
            ReservationAnalyticsResponse.DailyReservationPoint::count
        )
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("2026-12-15", 2L),
            org.assertj.core.groups.Tuple.tuple("2026-12-16", 0L),
            org.assertj.core.groups.Tuple.tuple("2026-12-17", 4L)
        );

    assertThat(result.statusDistribution())
        .extracting(
            ReservationAnalyticsResponse.StatusDistributionItem::status,
            ReservationAnalyticsResponse.StatusDistributionItem::count,
            ReservationAnalyticsResponse.StatusDistributionItem::percentage
        )
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("CONFIRMED", 3L, 50.0),
            org.assertj.core.groups.Tuple.tuple("CHECKED_IN", 1L, 16.7),
            org.assertj.core.groups.Tuple.tuple("CANCELLED", 1L, 16.7),
            org.assertj.core.groups.Tuple.tuple("COMPLETED", 1L, 16.7)
        );

    assertThat(result.monthlyTrends())
        .extracting(
            ReservationAnalyticsResponse.MonthlyTrendPoint::month,
            ReservationAnalyticsResponse.MonthlyTrendPoint::label,
            ReservationAnalyticsResponse.MonthlyTrendPoint::count
        )
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("2026-10", "Oct 2026", 2L),
            org.assertj.core.groups.Tuple.tuple("2026-11", "Nov 2026", 0L),
            org.assertj.core.groups.Tuple.tuple("2026-12", "Dec 2026", 4L)
        );

    assertThat(result.guestCountDistribution())
        .extracting(
            ReservationAnalyticsResponse.GuestCountBucket::bucket,
            ReservationAnalyticsResponse.GuestCountBucket::count
        )
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("1-2", 2L),
            org.assertj.core.groups.Tuple.tuple("3-4", 2L),
            org.assertj.core.groups.Tuple.tuple("5-6", 1L),
            org.assertj.core.groups.Tuple.tuple("7+", 1L)
        );
  }

  @Test
  void getAnalytics_last7Days_queriesBoundedWindowAndFillsSevenDays() {
    LocalDate expectedStart = LocalDate.of(2026, 12, 11);
    LocalDate expectedEnd = LocalDate.of(2026, 12, 17);

    when(reservations.findDailyReservationCountsBetween(expectedStart, expectedEnd))
        .thenReturn(List.<Object[]>of(new Object[]{LocalDate.of(2026, 12, 17), 3L}));
    when(reservations.findReservationStatusCountsBetween(expectedStart, expectedEnd))
        .thenReturn(List.<Object[]>of(new Object[]{"CONFIRMED", 3L}));
    when(reservations.findMonthlyReservationCountsBetween(expectedStart, expectedEnd))
        .thenReturn(List.<Object[]>of(new Object[]{2026, 12, 3L}));
    when(reservations.findGuestCountDistributionBetween(expectedStart, expectedEnd))
        .thenReturn(List.<Object[]>of(new Object[]{2, 3L}));

    ReservationAnalyticsResponse result = service.getAnalytics("LAST_7_DAYS", null, null);

    verify(reservations).findDailyReservationCountsBetween(expectedStart, expectedEnd);
    assertThat(result.startDate()).isEqualTo("2026-12-11");
    assertThat(result.endDate()).isEqualTo("2026-12-17");
    assertThat(result.dailyCounts()).hasSize(7);
    assertThat(result.dailyCounts().get(6).count()).isEqualTo(3L);
  }

  @Test
  void getAnalytics_invalidRangeOrPartialDates_throwsIllegalArgumentException() {
    assertThatThrownBy(() -> service.getAnalytics("LAST_YEAR", null, null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Invalid range");

    assertThatThrownBy(() -> service.getAnalytics("ALL", LocalDate.of(2026, 12, 1), null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Both startDate and endDate");

    assertThatThrownBy(
        () -> service.getAnalytics("ALL", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1))
    )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("startDate must be on or before endDate");
  }
}
