package com.restaurant.entity;
import jakarta.persistence.*; import jakarta.validation.constraints.NotBlank;
@Entity @Table(name="menu_category")
public class MenuCategory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long categoryId;
 @NotBlank private String categoryName; @Column(length=500) private String description; private Boolean active=true;
 public Long getCategoryId(){return categoryId;} public void setCategoryId(Long v){categoryId=v;}
 public String getCategoryName(){return categoryName;} public void setCategoryName(String v){categoryName=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public Boolean getActive(){return active;} public void setActive(Boolean v){active=v;}
}
