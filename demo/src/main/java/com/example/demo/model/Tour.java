package com.example.demo.model;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
public class Tour {
 @Min(0) private int id;
 @NotBlank(message="Вкажіть назву") @Size(max=150) private String name;
 @NotNull @DecimalMin("0.00") @DecimalMax("99999999.99") @Digits(integer=8,fraction=2) private BigDecimal price;
 @NotNull(message="Вкажіть дату початку") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) private LocalDate startDate;
 @NotNull(message="Вкажіть дату завершення") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) private LocalDate endDate;
 @Positive(message="Оберіть курорт") private int resortId;

 @Size(max=6000) private String description="";
 @NotBlank @Pattern(regexp="Море|Гори|Міста|Природа") private String category="Гори";
 @NotBlank @Pattern(regexp="mountains|bali|coast|iceland|cappadocia|carpathians") private String imageKey="mountains";
 @Min(1) @Max(100) private int capacity=12;
 private boolean published;
 private boolean demo;
 public String getDescription() { return description; }
 public void setDescription(String value) { description=value; }
 public String getCategory() { return category; }
 public void setCategory(String value) { category=value; }
 public String getImageKey() { return imageKey; }
 public void setImageKey(String value) { imageKey=value; }
 public int getCapacity() { return capacity; }
 public void setCapacity(int value) { capacity=value; }
 public boolean isPublished() { return published; }
 public void setPublished(boolean value) { published=value; }
 public boolean isDemo() { return demo; }
 public void setDemo(boolean value) { demo=value; }
 public Tour() {}
 public Tour(int id, String name, BigDecimal price, LocalDate startDate, LocalDate endDate, int resortId) { this.id = id; this.name = name; this.price = price; this.startDate = startDate; this.endDate = endDate; this.resortId = resortId; }
 public Tour(Tour other) { this(other.id, other.name, other.price, other.startDate, other.endDate, other.resortId); description=other.description;category=other.category;imageKey=other.imageKey;capacity=other.capacity;published=other.published;demo=other.demo; }
 public int getId() { return id; }
 public void setId(int value) { this.id = value; }
 public String getName() { return name; }
 public void setName(String value) { this.name = value; }
 public BigDecimal getPrice() { return price; }
 public void setPrice(BigDecimal value) { this.price = value; }
 public LocalDate getStartDate() { return startDate; }
 public void setStartDate(LocalDate value) { this.startDate = value; }
 public LocalDate getEndDate() { return endDate; }
 public void setEndDate(LocalDate value) { this.endDate = value; }
 public int getResortId() { return resortId; }
 public void setResortId(int value) { this.resortId = value; }
 @AssertTrue(message="Дата завершення не може передувати даті початку") public boolean isDateRangeValid() { return startDate == null || endDate == null || !endDate.isBefore(startDate); }
}
