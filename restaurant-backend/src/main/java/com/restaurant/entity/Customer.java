package com.restaurant.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
@Entity @Table(name="customer")
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long customerId;
 @NotBlank private String customerName; @NotBlank @Pattern(regexp="^[0-9+() -]{7,20}$",message="Enter a valid phone number") private String phone;
 @Email private String email; @Column(length=500) private String notes;
 public Long getCustomerId(){return customerId;} public void setCustomerId(Long v){customerId=v;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
