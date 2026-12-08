package com.example.demo.model;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.math.BigDecimal;
public class TourFilter {
 @Size(max=150) private String q="";
 @Size(max=200) private String destination="";
 @Size(max=30) private String category="";
 @DecimalMin("0") private BigDecimal maxPrice;
 @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) private LocalDate departureFrom;
 @Pattern(regexp="soon|priceAsc|priceDesc") private String sort="soon";
 public String getQ(){return q;}public void setQ(String v){q=v;}
 public String getDestination(){return destination;}public void setDestination(String v){destination=v;}
 public String getCategory(){return category;}public void setCategory(String v){category=v;}
 public BigDecimal getMaxPrice(){return maxPrice;}public void setMaxPrice(BigDecimal v){maxPrice=v;}
 public LocalDate getDepartureFrom(){return departureFrom;}public void setDepartureFrom(LocalDate v){departureFrom=v;}
 public String getSort(){return sort;}public void setSort(String v){sort=v;}
}

