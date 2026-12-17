package com.restaurant.service;

import com.restaurant.dto.ReservationAnalyticsResponse;
import com.restaurant.dto.ReservationAnalyticsResponse.AnalyticsSummary;
import com.restaurant.dto.ReservationAnalyticsResponse.DailyReservationPoint;
import com.restaurant.dto.ReservationAnalyticsResponse.GuestCountBucket;
import com.restaurant.dto.ReservationAnalyticsResponse.MonthlyTrendPoint;
import com.restaurant.dto.ReservationAnalyticsResponse.StatusDistributionItem;
import com.restaurant.repository.ReservationRepository;
import java.sql.Date;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Computes reservation analytics directly from persisted MySQL reservation records.
 */
@Service
@Transactional(readOnly = true)
public class DashboardAnalyticsService {

  private static final DateTimeFormatter DAILY_LABEL_FORMATTER =
      DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
  private static final DateTimeFormatter MONTHLY_LABEL_FORMATTER =
      DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

  private static final long MAX_GAP_FILL_DAYS = 62;
  private static final long MAX_AUTO_GAP_FILL_DAYS = 30;
  private static final long MAX_GAP_FILL_MONTHS = 24;

  private static final Map<String, String> STATUS_LABELS = createStatusLabels();

  private final ReservationRepository reservations;
  private final Clock clock;

  @Autowired
  public DashboardAnalyticsService(ReservationRepository reservations) {
    this(reservations, Clock.systemDefaultZone());
  }

  DashboardAnalyticsService(ReservationRepository reservations, Clock clock) {
    this.reservations = reservations;
    this.clock = clock;
  }

  private static Map<String, String> createStatusLabels() {
    Map<String, String> labels = new LinkedHashMap<>();
    labels.put("CONFIRMED", "Confirmed");
    labels.put("CHECKED_IN", "Checked-in");
    labels.put("CANCELLED", "Cancelled");
    labels.put("COMPLETED", "Completed");
    return labels;
  }

  /**
   * Builds all reservation analytics charts and summary metrics for the requested range or custom dates.
   */
  public ReservationAnalyticsResponse getAnalytics(String range, LocalDate startDate, LocalDate endDate) {
    DateRange resolved = resolveDateRange(range, startDate, endDate);

    List<Object[]> dailyRows = resolved.bounded()
        ? reservations.findDailyReservationCountsBetween(resolved.startDate(), resolved.endDate())
        : reservations.findDailyReservationCounts();

    List<Object[]> statusRows = resolved.bounded()
        ? reservations.findReservationStatusCountsBetween(resolved.startDate(), resolved.endDate())
        : reservations.findReservationStatusCounts();

    List<Object[]> monthlyRows = resolved.bounded()
        ? reservations.findMonthlyReservationCountsBetween(resolved.startDate(), resolved.endDate())
        : reservations.findMonthlyReservationCounts();

    List<Object[]> guestRows = resolved.bounded()
        ? reservations.findGuestCountDistributionBetween(resolved.startDate(), resolved.endDate())
        : reservations.findGuestCountDistribution();

    List<DailyReservationPoint> dailyCounts = buildDailyCounts(dailyRows, resolved);
    Map<String, Long> statusTotals = aggregateStatuses(statusRows);
    long totalReservations = statusTotals.values().stream().mapToLong(Long::longValue).sum();
    List<StatusDistributionItem> statusDistribution = buildStatusDistribution(statusTotals, totalReservations);
    List<MonthlyTrendPoint> monthlyTrends = buildMonthlyTrends(monthlyRows);
    GuestAggregation guestAggregation = buildGuestDistribution(guestRows);

    long activeCount = statusTotals.getOrDefault("CONFIRMED", 0L)
        + statusTotals.getOrDefault("CHECKED_IN", 0L);
    long completedCount = statusTotals.getOrDefault("COMPLETED", 0L);
    long cancelledCount = statusTotals.getOrDefault("CANCELLED", 0L);

    double averagePartySize = totalReservations > 0
        ? roundOneDecimal((guestAggregation.totalGuests() * 1.0) / totalReservations)
        : 0.0;
    double completionRate = totalReservations > 0
        ? roundOneDecimal((completedCount * 100.0) / totalReservations)
        : 0.0;
    double cancellationRate = totalReservations > 0
        ? roundOneDecimal((cancelledCount * 100.0) / totalReservations)
        : 0.0;

    AnalyticsSummary summary = new AnalyticsSummary(
        totalReservations,
        guestAggregation.totalGuests(),
        averagePartySize,
        activeCount,
        completionRate,
        cancellationRate
    );

    return new ReservationAnalyticsResponse(
        resolved.rangeKey(),
        resolved.startDate() != null ? resolved.startDate().toString() : null,
        resolved.endDate() != null ? resolved.endDate().toString() : null,
        summary,
        dailyCounts,
        statusDistribution,
        monthlyTrends,
        guestAggregation.buckets()
    );
  }

  private DateRange resolveDateRange(String range, LocalDate startDate, LocalDate endDate) {
    if (startDate != null || endDate != null) {
      if (startDate == null || endDate == null) {
        throw new IllegalArgumentException("Both startDate and endDate are required for a custom date range.");
      }
      if (startDate.isAfter(endDate)) {
        throw new IllegalArgumentException("startDate must be on or before endDate.");
      }
      return new DateRange("CUSTOM", startDate, endDate, true);
    }

    String normalizedRange = range == null || range.isBlank()
        ? "ALL"
        : range.trim().toUpperCase(Locale.ROOT);
    LocalDate today = LocalDate.now(clock);

    return switch (normalizedRange) {
      case "ALL" -> new DateRange("ALL", null, null, false);
      case "LAST_7_DAYS", "7D" -> new DateRange("LAST_7_DAYS", today.minusDays(6), today, true);
      case "LAST_30_DAYS", "30D" -> new DateRange("LAST_30_DAYS", today.minusDays(29), today, true);
      case "THIS_MONTH" -> new DateRange(
          "THIS_MONTH",
          today.withDayOfMonth(1),
          today.withDayOfMonth(today.lengthOfMonth()),
          true
      );
      default -> throw new IllegalArgumentException(
          "Invalid range. Use ALL, LAST_7_DAYS, LAST_30_DAYS, or THIS_MONTH.");
    };
  }

  private List<DailyReservationPoint> buildDailyCounts(List<Object[]> rows, DateRange resolved) {
    TreeMap<LocalDate, Long> countsByDate = new TreeMap<>();
    for (Object[] row : rows) {
      LocalDate date = toLocalDate(row[0]);
      long count = toLong(row[1]);
      countsByDate.merge(date, count, Long::sum);
    }

    LocalDate fillStart = null;
    LocalDate fillEnd = null;
    if (resolved.bounded()) {
      long span = ChronoUnit.DAYS.between(resolved.startDate(), resolved.endDate());
      if (span <= MAX_GAP_FILL_DAYS) {
        fillStart = resolved.startDate();
        fillEnd = resolved.endDate();
      }
    } else if (!countsByDate.isEmpty()) {
      LocalDate minDate = countsByDate.firstKey();
      LocalDate maxDate = countsByDate.lastKey();
      if (ChronoUnit.DAYS.between(minDate, maxDate) <= MAX_AUTO_GAP_FILL_DAYS) {
        fillStart = minDate;
        fillEnd = maxDate;
      }
    }

    List<DailyReservationPoint> result = new ArrayList<>();
    if (fillStart != null && fillEnd != null) {
      LocalDate cursor = fillStart;
      while (!cursor.isAfter(fillEnd)) {
        long count = countsByDate.getOrDefault(cursor, 0L);
        result.add(new DailyReservationPoint(
            cursor.toString(),
            cursor.format(DAILY_LABEL_FORMATTER),
            count
        ));
        cursor = cursor.plusDays(1);
      }
      return result;
    }

    for (Map.Entry<LocalDate, Long> entry : countsByDate.entrySet()) {
      LocalDate date = entry.getKey();
      result.add(new DailyReservationPoint(
          date.toString(),
          date.format(DAILY_LABEL_FORMATTER),
          entry.getValue()
      ));
    }
    return result;
  }

  private Map<String, Long> aggregateStatuses(List<Object[]> rows) {
    Map<String, Long> totals = new LinkedHashMap<>();
    for (String key : STATUS_LABELS.keySet()) {
      totals.put(key, 0L);
    }
    for (Object[] row : rows) {
      String normalizedStatus = normalizeStatus(row[0] != null ? row[0].toString() : null);
      if (totals.containsKey(normalizedStatus)) {
        totals.merge(normalizedStatus, toLong(row[1]), Long::sum);
      }
    }
    return totals;
  }

  private List<StatusDistributionItem> buildStatusDistribution(
      Map<String, Long> statusTotals,
      long totalReservations
  ) {
    List<StatusDistributionItem> items = new ArrayList<>();
    for (Map.Entry<String, String> entry : STATUS_LABELS.entrySet()) {
      String code = entry.getKey();
      long count = statusTotals.getOrDefault(code, 0L);
      double percentage = totalReservations > 0
          ? roundOneDecimal((count * 100.0) / totalReservations)
          : 0.0;
      items.add(new StatusDistributionItem(code, entry.getValue(), count, percentage));
    }
    return items;
  }

  private List<MonthlyTrendPoint> buildMonthlyTrends(List<Object[]> rows) {
    TreeMap<YearMonth, Long> countsByMonth = new TreeMap<>();
    for (Object[] row : rows) {
      int year = toInt(row[0]);
      int month = toInt(row[1]);
      long count = toLong(row[2]);
      countsByMonth.merge(YearMonth.of(year, month), count, Long::sum);
    }

    if (countsByMonth.isEmpty()) {
      return List.of();
    }

    YearMonth minMonth = countsByMonth.firstKey();
    YearMonth maxMonth = countsByMonth.lastKey();
    long monthSpan = ChronoUnit.MONTHS.between(minMonth, maxMonth);

    List<MonthlyTrendPoint> result = new ArrayList<>();
    if (monthSpan <= MAX_GAP_FILL_MONTHS) {
      YearMonth cursor = minMonth;
      while (!cursor.isAfter(maxMonth)) {
        result.add(new MonthlyTrendPoint(
            cursor.toString(),
            cursor.format(MONTHLY_LABEL_FORMATTER),
            countsByMonth.getOrDefault(cursor, 0L)
        ));
        cursor = cursor.plusMonths(1);
      }
      return result;
    }

    for (Map.Entry<YearMonth, Long> entry : countsByMonth.entrySet()) {
      YearMonth ym = entry.getKey();
      result.add(new MonthlyTrendPoint(
          ym.toString(),
          ym.format(MONTHLY_LABEL_FORMATTER),
          entry.getValue()
      ));
    }
    return result;
  }

  private GuestAggregation buildGuestDistribution(List<Object[]> rows) {
    long bucket1To2 = 0;
    long bucket3To4 = 0;
    long bucket5To6 = 0;
    long bucket7Plus = 0;
    long totalGuests = 0;

    for (Object[] row : rows) {
      if (row[0] == null) {
        continue;
      }
      int guestCount = toInt(row[0]);
      long reservationCount = toLong(row[1]);
      if (guestCount < 1 || reservationCount <= 0) {
        continue;
      }
      totalGuests += (long) guestCount * reservationCount;
      if (guestCount <= 2) {
        bucket1To2 += reservationCount;
      } else if (guestCount <= 4) {
        bucket3To4 += reservationCount;
      } else if (guestCount <= 6) {
        bucket5To6 += reservationCount;
      } else {
        bucket7Plus += reservationCount;
      }
    }

    List<GuestCountBucket> buckets = List.of(
        new GuestCountBucket("1-2", "1–2 guests", bucket1To2),
        new GuestCountBucket("3-4", "3–4 guests", bucket3To4),
        new GuestCountBucket("5-6", "5–6 guests", bucket5To6),
        new GuestCountBucket("7+", "7+ guests", bucket7Plus)
    );
    return new GuestAggregation(buckets, totalGuests);
  }

  private String normalizeStatus(String raw) {
    if (raw == null || raw.isBlank()) {
      return "CONFIRMED";
    }
    String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
    if ("CANCELED".equals(normalized)) {
      return "CANCELLED";
    }
    return normalized;
  }

  private LocalDate toLocalDate(Object value) {
    if (value instanceof LocalDate ld) {
      return ld;
    }
    if (value instanceof Date sqlDate) {
      return sqlDate.toLocalDate();
    }
    return LocalDate.parse(value.toString());
  }

  private int toInt(Object value) {
    return ((Number) value).intValue();
  }

  private long toLong(Object value) {
    return ((Number) value).longValue();
  }

  private double roundOneDecimal(double value) {
    return Math.round(value * 10.0) / 10.0;
  }

  private record DateRange(String rangeKey, LocalDate startDate, LocalDate endDate, boolean bounded) {}

  private record GuestAggregation(List<GuestCountBucket> buckets, long totalGuests) {}
}
