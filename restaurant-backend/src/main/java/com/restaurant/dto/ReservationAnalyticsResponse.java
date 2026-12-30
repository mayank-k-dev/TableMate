package com.restaurant.dto;

import java.util.List;

/**
 * Aggregated reservation analytics payload computed from persisted MySQL reservation records.
 */
public record ReservationAnalyticsResponse(
    String range,
    String startDate,
    String endDate,
    AnalyticsSummary summary,
    List<DailyReservationPoint> dailyCounts,
    List<StatusDistributionItem> statusDistribution,
    List<MonthlyTrendPoint> monthlyTrends,
    List<GuestCountBucket> guestCountDistribution
) {
  public record AnalyticsSummary(
      long totalReservations,
      long totalGuests,
      double averagePartySize,
      long activeReservations,
      double completionRate,
      double cancellationRate
  ) {}

  public record DailyReservationPoint(
      String date,
      String label,
      long count
  ) {}

  public record StatusDistributionItem(
      String status,
      String label,
      long count,
      double percentage
  ) {}

  public record MonthlyTrendPoint(
      String month,
      String label,
      long count
  ) {}

  public record GuestCountBucket(
      String bucket,
      String label,
      long count
  ) {}
}
