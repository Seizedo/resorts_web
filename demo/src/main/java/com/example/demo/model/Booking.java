package com.example.demo.model;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
public class Booking {
 @Min(0) private int id;
 @NotBlank(message="Вкажіть ім’я туриста") @Size(max=150) private String touristName;
 @NotBlank(message="Вкажіть контактну інформацію") @Size(max=250) private String contactInfo;
 @Positive(message="Оберіть тур") private int tourId;
 @NotNull(message="Оберіть статус") private BookingStatus status;

 private Long customerId;
 @Min(1) @Max(8) private int guests=1;
 private BigDecimal totalPrice;
 private java.time.LocalDateTime createdAt;
 @Size(max=1000) private String note="";
 public Long getCustomerId() { return customerId; }
 public void setCustomerId(Long value) { customerId=value; }
 public int getGuests() { return guests; }
 public void setGuests(int value) { guests=value; }
 public BigDecimal getTotalPrice() { return totalPrice; }
 public void setTotalPrice(BigDecimal value) { totalPrice=value; }
 public java.time.LocalDateTime getCreatedAt() { return createdAt; }
 public void setCreatedAt(java.time.LocalDateTime value) { createdAt=value; }
 public String getNote() { return note; }
 public void setNote(String value) { note=value; }
 public Booking() {}
 public Booking(int id, String touristName, String contactInfo, int tourId, BookingStatus status) { this.id = id; this.touristName = touristName; this.contactInfo = contactInfo; this.tourId = tourId; this.status = status; }
 public Booking(Booking other) { this(other.id, other.touristName, other.contactInfo, other.tourId, other.status);customerId=other.customerId;guests=other.guests;totalPrice=other.totalPrice;createdAt=other.createdAt;note=other.note; }
 public int getId() { return id; }
 public void setId(int value) { this.id = value; }
 public String getTouristName() { return touristName; }
 public void setTouristName(String value) { this.touristName = value; }
 public String getContactInfo() { return contactInfo; }
 public void setContactInfo(String value) { this.contactInfo = value; }
 public int getTourId() { return tourId; }
 public void setTourId(int value) { this.tourId = value; }
 public BookingStatus getStatus() { return status; }
 public void setStatus(BookingStatus value) { this.status = value; }
 
}
