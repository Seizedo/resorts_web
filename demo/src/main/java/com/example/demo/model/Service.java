package com.example.demo.model;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
public class Service {
 @Min(0) private int id;
 @NotBlank(message="Вкажіть назву") @Size(max=150) private String name;
 @NotBlank(message="Вкажіть опис") @Size(max=2000) private String description;
 @Positive(message="Оберіть курорт") private int resortId;
 public Service() {}
 public Service(int id, String name, String description, int resortId) { this.id = id; this.name = name; this.description = description; this.resortId = resortId; }
 public Service(Service other) { this(other.id, other.name, other.description, other.resortId); }
 public int getId() { return id; }
 public void setId(int value) { this.id = value; }
 public String getName() { return name; }
 public void setName(String value) { this.name = value; }
 public String getDescription() { return description; }
 public void setDescription(String value) { this.description = value; }
 public int getResortId() { return resortId; }
 public void setResortId(int value) { this.resortId = value; }
 
}
