package com.restaurant.repository;

import com.restaurant.entity.Reservation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

  List<Reservation> findByReservationDateAndDiningTable_TableId(LocalDate date, Long tableId);

  long countByReservationDateAndStatusIn(LocalDate date, List<String> statuses);

  @Query("""
      SELECT r.reservationDate, COUNT(r)
      FROM Reservation r
      GROUP BY r.reservationDate
      ORDER BY r.reservationDate ASC
      """)
  List<Object[]> findDailyReservationCounts();

  @Query("""
      SELECT r.reservationDate, COUNT(r)
      FROM Reservation r
      WHERE r.reservationDate BETWEEN :startDate AND :endDate
      GROUP BY r.reservationDate
      ORDER BY r.reservationDate ASC
      """)
  List<Object[]> findDailyReservationCountsBetween(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate
  );

  @Query("""
      SELECT r.status, COUNT(r)
      FROM Reservation r
      GROUP BY r.status
      """)
  List<Object[]> findReservationStatusCounts();

  @Query("""
      SELECT r.status, COUNT(r)
      FROM Reservation r
      WHERE r.reservationDate BETWEEN :startDate AND :endDate
      GROUP BY r.status
      """)
  List<Object[]> findReservationStatusCountsBetween(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate
  );

  @Query("""
      SELECT YEAR(r.reservationDate), MONTH(r.reservationDate), COUNT(r)
      FROM Reservation r
      GROUP BY YEAR(r.reservationDate), MONTH(r.reservationDate)
      ORDER BY YEAR(r.reservationDate) ASC, MONTH(r.reservationDate) ASC
      """)
  List<Object[]> findMonthlyReservationCounts();

  @Query("""
      SELECT YEAR(r.reservationDate), MONTH(r.reservationDate), COUNT(r)
      FROM Reservation r
      WHERE r.reservationDate BETWEEN :startDate AND :endDate
      GROUP BY YEAR(r.reservationDate), MONTH(r.reservationDate)
      ORDER BY YEAR(r.reservationDate) ASC, MONTH(r.reservationDate) ASC
      """)
  List<Object[]> findMonthlyReservationCountsBetween(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate
  );

  @Query("""
      SELECT r.guestCount, COUNT(r)
      FROM Reservation r
      GROUP BY r.guestCount
      ORDER BY r.guestCount ASC
      """)
  List<Object[]> findGuestCountDistribution();

  @Query("""
      SELECT r.guestCount, COUNT(r)
      FROM Reservation r
      WHERE r.reservationDate BETWEEN :startDate AND :endDate
      GROUP BY r.guestCount
      ORDER BY r.guestCount ASC
      """)
  List<Object[]> findGuestCountDistributionBetween(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate
  );
}
