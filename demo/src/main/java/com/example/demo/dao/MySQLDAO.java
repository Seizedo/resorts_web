package com.example.demo.dao;
import com.example.demo.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
@Repository @Profile("!memory")
public class MySQLDAO implements IMyDAO {
 private final JdbcTemplate jdbc;
 public MySQLDAO(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 private static String like(String keyword) {
   return "%"+keyword.replace("!","!!").replace("%","!%").replace("_","!_")+"%";
 }
 private static final RowMapper<Resort> RESORT = (rs,n) -> new Resort(rs.getInt("ResortID"), rs.getString("Name"), rs.getString("Location"), rs.getString("Type"), rs.getBigDecimal("Rating"));
 public List<Resort> findResorts(String keyword) { return jdbc.query("SELECT * FROM Resorts WHERE Name LIKE ? ESCAPE '!' ORDER BY ResortID", RESORT, like(keyword)); }
 public Optional<Resort> findResort(int id) { return jdbc.query("SELECT * FROM Resorts WHERE ResortID=?", RESORT, id).stream().findFirst(); }
 public void addResort(Resort v) { jdbc.update("INSERT INTO Resorts (Name,Location,Type,Rating) VALUES (?,?,?,?)", v.getName(), v.getLocation(), v.getType(), v.getRating()); }
 public boolean updateResort(Resort v) { int count=jdbc.update("UPDATE Resorts SET Name=?,Location=?,Type=?,Rating=? WHERE ResortID=?", v.getName(), v.getLocation(), v.getType(), v.getRating(), v.getId()); return count>0 || findResort(v.getId()).isPresent(); }
 public boolean deleteResort(int id) { return jdbc.update("DELETE FROM Resorts WHERE ResortID=?",id)>0; }
 private static final RowMapper<Service> SERVICE = (rs,n) -> new Service(rs.getInt("ServiceID"), rs.getString("Name"), rs.getString("Description"), rs.getInt("ResortID"));
 public List<Service> findServices(String keyword) { return jdbc.query("SELECT * FROM Services WHERE Name LIKE ? ESCAPE '!' ORDER BY ServiceID", SERVICE, like(keyword)); }
 public Optional<Service> findService(int id) { return jdbc.query("SELECT * FROM Services WHERE ServiceID=?", SERVICE, id).stream().findFirst(); }
 public void addService(Service v) { jdbc.update("INSERT INTO Services (Name,Description,ResortID) VALUES (?,?,?)", v.getName(), v.getDescription(), v.getResortId()); }
 public boolean updateService(Service v) { int count=jdbc.update("UPDATE Services SET Name=?,Description=?,ResortID=? WHERE ServiceID=?", v.getName(), v.getDescription(), v.getResortId(), v.getId()); return count>0 || findService(v.getId()).isPresent(); }
 public boolean deleteService(int id) { return jdbc.update("DELETE FROM Services WHERE ServiceID=?",id)>0; }
 
 private static final RowMapper<Tour> TOUR=(rs,n)-> {
  Tour t=new Tour(rs.getInt("TourID"),rs.getString("Name"),rs.getBigDecimal("Price"),rs.getObject("StartDate",LocalDate.class),rs.getObject("EndDate",LocalDate.class),rs.getInt("ResortID"));
  t.setDescription(rs.getString("Description"));t.setCategory(rs.getString("Category"));t.setImageKey(rs.getString("ImageKey"));t.setCapacity(rs.getInt("Capacity"));t.setPublished(rs.getBoolean("Published"));t.setDemo(rs.getBoolean("Demo"));return t;
 };
 public List<Tour> findTours(String keyword) { return jdbc.query("SELECT * FROM Tours WHERE Name LIKE ? ESCAPE '!' ORDER BY TourID", TOUR, like(keyword)); }
 public Optional<Tour> findTour(int id) { return jdbc.query("SELECT * FROM Tours WHERE TourID=?", TOUR, id).stream().findFirst(); }
 public void addTour(Tour v) { jdbc.update("INSERT INTO Tours (Name,Price,StartDate,EndDate,ResortID,Description,Category,ImageKey,Capacity,Published,Demo) VALUES (?,?,?,?,?,?,?,?,?,?,?)", v.getName(), v.getPrice(), v.getStartDate(), v.getEndDate(), v.getResortId(),v.getDescription(),v.getCategory(),v.getImageKey(),v.getCapacity(),v.isPublished(),v.isDemo()); }
 public boolean updateTour(Tour v) { int count=jdbc.update("UPDATE Tours SET Name=?,Price=?,StartDate=?,EndDate=?,ResortID=?,Description=?,Category=?,ImageKey=?,Capacity=?,Published=?,Demo=? WHERE TourID=?", v.getName(), v.getPrice(), v.getStartDate(), v.getEndDate(), v.getResortId(),v.getDescription(),v.getCategory(),v.getImageKey(),v.getCapacity(),v.isPublished(),v.isDemo(), v.getId()); return count>0 || findTour(v.getId()).isPresent(); }
 public boolean deleteTour(int id) { return jdbc.update("DELETE FROM Tours WHERE TourID=?",id)>0; }
 
 private static final RowMapper<Booking> BOOKING=(rs,n)-> {
  Booking b=new Booking(rs.getInt("BookingID"),rs.getString("TouristName"),rs.getString("ContactInfo"),rs.getInt("TourID"),BookingStatus.valueOf(rs.getString("Status")));
  b.setCustomerId(rs.getObject("CustomerID",Long.class));b.setGuests(rs.getInt("Guests"));b.setTotalPrice(rs.getBigDecimal("TotalPrice"));b.setCreatedAt(rs.getObject("CreatedAt",java.time.LocalDateTime.class));b.setNote(rs.getString("Note"));return b;
 };
 public List<Booking> findBookings(String keyword) { return jdbc.query("SELECT * FROM Bookings WHERE TouristName LIKE ? ESCAPE '!' ORDER BY BookingID", BOOKING, like(keyword)); }
 public Optional<Booking> findBooking(int id) { return jdbc.query("SELECT * FROM Bookings WHERE BookingID=?", BOOKING, id).stream().findFirst(); }
 public void addBooking(Booking v) { jdbc.update("INSERT INTO Bookings (TouristName,ContactInfo,TourID,Status,CustomerID,Guests,TotalPrice,Note) VALUES (?,?,?,?,?,?,?,?)", v.getTouristName(), v.getContactInfo(), v.getTourId(), v.getStatus().name(),v.getCustomerId(),v.getGuests(),v.getTotalPrice(),v.getNote()); }
 public boolean updateBooking(Booking v) { int count=jdbc.update("UPDATE Bookings SET TouristName=?,ContactInfo=?,TourID=?,Status=?,Guests=?,TotalPrice=?,Note=? WHERE BookingID=?", v.getTouristName(), v.getContactInfo(), v.getTourId(), v.getStatus().name(),v.getGuests(),v.getTotalPrice(),v.getNote(), v.getId()); return count>0 || findBooking(v.getId()).isPresent(); }

 public Optional<Tour> lockTour(int id) { return jdbc.query("SELECT * FROM Tours WHERE TourID=? FOR UPDATE",TOUR,id).stream().findFirst(); }
 public List<Booking> lockTourBookings(int tourId) { return jdbc.query("SELECT * FROM Bookings WHERE TourID=? FOR UPDATE",BOOKING,tourId); }
 public List<Booking> findCustomerBookings(long customerId) { return jdbc.query("SELECT * FROM Bookings WHERE CustomerID=? ORDER BY BookingID DESC",BOOKING,customerId); }
 public boolean deleteBooking(int id) { return jdbc.update("DELETE FROM Bookings WHERE BookingID=?",id)>0; }
}
