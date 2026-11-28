package com.restaurant.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal;
@Entity @Table(name="menu_item")
public class MenuItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long itemId;
 @NotBlank private String itemCode; @NotBlank private String itemName;
 @ManyToOne(optional=false) @JoinColumn(name="category_id",nullable=false) private MenuCategory category;
 @NotNull @DecimalMin("0.01") private BigDecimal price; private String dietaryLabel; private Boolean availabilityStatus=true;
 public Long getItemId(){return itemId;} public void setItemId(Long v){itemId=v;}
 public String getItemCode(){return itemCode;} public void setItemCode(String v){itemCode=v;}
 public String getItemName(){return itemName;} public void setItemName(String v){itemName=v;}
 public MenuCategory getCategory(){return category;} public void setCategory(MenuCategory v){category=v;}
 public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
 public String getDietaryLabel(){return dietaryLabel;} public void setDietaryLabel(String v){dietaryLabel=v;}
 public Boolean getAvailabilityStatus(){return availabilityStatus;} public void setAvailabilityStatus(Boolean v){availabilityStatus=v;}
}
