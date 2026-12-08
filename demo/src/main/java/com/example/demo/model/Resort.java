package com.example.demo.model;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
public class Resort {
 @Min(0) private int id;
 @NotBlank(message="Вкажіть назву") @Size(max=150) private String name;
 @NotBlank(message="Вкажіть місце") @Size(max=200) private String location;
 @NotBlank(message="Вкажіть тип") @Size(max=80) private String type;
 @NotNull @DecimalMin("0.0") @DecimalMax("5.0") @Digits(integer=1,fraction=1) private BigDecimal rating;
 public Resort() {}
 public Resort(int id, String name, String location, String type, BigDecimal rating) { this.id = id; this.name = name; this.location = location; this.type = type; this.rating = rating; }
 public Resort(Resort other) { this(other.id, other.name, other.location, other.type, other.rating); }
 public int getId() { return id; }
 public void setId(int value) { this.id = value; }
 public String getName() { return name; }
 public void setName(String value) { this.name = value; }
 public String getLocation() { return location; }
 public void setLocation(String value) { this.location = value; }
 public String getType() { return type; }
 public void setType(String value) { this.type = value; }
 public BigDecimal getRating() { return rating; }
 public void setRating(BigDecimal value) { this.rating = value; }
 
}
