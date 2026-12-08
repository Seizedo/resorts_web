package com.example.demo.dao;
import com.example.demo.model.*;
import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
@Repository @Profile("memory")
public class InMemoryDAO implements IMyDAO {
 public synchronized Optional<Tour> lockTour(int id) { return findTour(id); }
 public synchronized List<Booking> lockTourBookings(int tourId) { return bookings.values().stream().filter(b->b.getTourId()==tourId).map(Booking::new).toList(); }
 public synchronized List<Booking> findCustomerBookings(long customerId) { return bookings.values().stream().filter(b->Objects.equals(b.getCustomerId(),customerId)).sorted(Comparator.comparing(Booking::getId).reversed()).map(Booking::new).toList(); }

 private final Map<Integer,Resort> resorts=new LinkedHashMap<>();
 private int nextResortId=1;
 public synchronized List<Resort> findResorts(String keyword) { return resorts.values().stream().filter(v->v.getName().toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))).map(Resort::new).toList(); }
 public synchronized Optional<Resort> findResort(int id) { return Optional.ofNullable(resorts.get(id)).map(Resort::new); }
 public synchronized void addResort(Resort value) { Resort copy=new Resort(value); copy.setId(nextResortId++); resorts.put(copy.getId(),copy); }
 public synchronized boolean updateResort(Resort value) { if(!resorts.containsKey(value.getId())) return false; resorts.put(value.getId(),new Resort(value)); return true; }
 public synchronized boolean deleteResort(int id) { return resorts.remove(id)!=null; }
 private final Map<Integer,Service> services=new LinkedHashMap<>();
 private int nextServiceId=1;
 public synchronized List<Service> findServices(String keyword) { return services.values().stream().filter(v->v.getName().toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))).map(Service::new).toList(); }
 public synchronized Optional<Service> findService(int id) { return Optional.ofNullable(services.get(id)).map(Service::new); }
 public synchronized void addService(Service value) { Service copy=new Service(value); copy.setId(nextServiceId++); services.put(copy.getId(),copy); }
 public synchronized boolean updateService(Service value) { if(!services.containsKey(value.getId())) return false; services.put(value.getId(),new Service(value)); return true; }
 public synchronized boolean deleteService(int id) { return services.remove(id)!=null; }
 private final Map<Integer,Tour> tours=new LinkedHashMap<>();
 private int nextTourId=1;
 public synchronized List<Tour> findTours(String keyword) { return tours.values().stream().filter(v->v.getName().toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))).map(Tour::new).toList(); }
 public synchronized Optional<Tour> findTour(int id) { return Optional.ofNullable(tours.get(id)).map(Tour::new); }
 public synchronized void addTour(Tour value) { Tour copy=new Tour(value); copy.setId(nextTourId++); tours.put(copy.getId(),copy); }
 public synchronized boolean updateTour(Tour value) { if(!tours.containsKey(value.getId())) return false; tours.put(value.getId(),new Tour(value)); return true; }
 public synchronized boolean deleteTour(int id) { return tours.remove(id)!=null; }
 private final Map<Integer,Booking> bookings=new LinkedHashMap<>();
 private int nextBookingId=1;
 public synchronized List<Booking> findBookings(String keyword) { return bookings.values().stream().filter(v->v.getTouristName().toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))).map(Booking::new).toList(); }
 public synchronized Optional<Booking> findBooking(int id) { return Optional.ofNullable(bookings.get(id)).map(Booking::new); }
 public synchronized void addBooking(Booking value) { Booking copy=new Booking(value); copy.setId(nextBookingId++); bookings.put(copy.getId(),copy); }
 public synchronized boolean updateBooking(Booking value) { if(!bookings.containsKey(value.getId())) return false; bookings.put(value.getId(),new Booking(value)); return true; }
 public synchronized boolean deleteBooking(int id) { return bookings.remove(id)!=null; }
}
