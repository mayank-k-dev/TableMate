package com.restaurant.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
@Entity @Table(name="dining_table")
public class DiningTable {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long tableId;
 @NotBlank private String tableNumber; @NotNull @Min(1) private Integer seatingCapacity;
 private String sectionName; private String tableStatus="ACTIVE";
 public Long getTableId(){return tableId;} public void setTableId(Long v){tableId=v;}
 public String getTableNumber(){return tableNumber;} public void setTableNumber(String v){tableNumber=v;}
 public Integer getSeatingCapacity(){return seatingCapacity;} public void setSeatingCapacity(Integer v){seatingCapacity=v;}
 public String getSectionName(){return sectionName;} public void setSectionName(String v){sectionName=v;}
 public String getTableStatus(){return tableStatus;} public void setTableStatus(String v){tableStatus=v;}
}
