package com.restaurant.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.time.LocalDate; import java.time.LocalTime;
@Entity @Table(name="reservation", indexes={@Index(name="idx_reservation_table_date",columnList="table_id,reservation_date")})
public class Reservation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long reservationId;
 @Column(unique=true,nullable=false) private String reservationCode;
 @ManyToOne(optional=false) @JoinColumn(name="customer_id",nullable=false) private Customer customer;
 @ManyToOne(optional=false) @JoinColumn(name="table_id",nullable=false) private DiningTable diningTable;
 @NotNull private LocalDate reservationDate; @NotNull private LocalTime startTime; @NotNull private LocalTime endTime;
 @NotNull @Min(1) private Integer guestCount; private String status="CONFIRMED"; @Column(length=500) private String specialRequest;
 @PrePersist void createCode(){ if(reservationCode==null || reservationCode.isBlank()) reservationCode="RES-"+System.currentTimeMillis(); }
 public Long getReservationId(){return reservationId;} public void setReservationId(Long v){reservationId=v;}
 public String getReservationCode(){return reservationCode;} public void setReservationCode(String v){reservationCode=v;}
 public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public DiningTable getDiningTable(){return diningTable;} public void setDiningTable(DiningTable v){diningTable=v;}
 public LocalDate getReservationDate(){return reservationDate;} public void setReservationDate(LocalDate v){reservationDate=v;}
 public LocalTime getStartTime(){return startTime;} public void setStartTime(LocalTime v){startTime=v;}
 public LocalTime getEndTime(){return endTime;} public void setEndTime(LocalTime v){endTime=v;}
 public Integer getGuestCount(){return guestCount;} public void setGuestCount(Integer v){guestCount=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getSpecialRequest(){return specialRequest;} public void setSpecialRequest(String v){specialRequest=v;}
}
