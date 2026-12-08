package com.example.demo.dao;
import com.example.demo.model.*;
import java.util.*;
public interface IMyDAO {
 Optional<Tour> lockTour(int id);
 List<Booking> lockTourBookings(int tourId);
 List<Booking> findCustomerBookings(long customerId);
 List<Resort> findResorts(String keyword);
 Optional<Resort> findResort(int id);
 void addResort(Resort value);
 boolean updateResort(Resort value);
 boolean deleteResort(int id);
 List<Service> findServices(String keyword);
 Optional<Service> findService(int id);
 void addService(Service value);
 boolean updateService(Service value);
 boolean deleteService(int id);
 List<Tour> findTours(String keyword);
 Optional<Tour> findTour(int id);
 void addTour(Tour value);
 boolean updateTour(Tour value);
 boolean deleteTour(int id);
 List<Booking> findBookings(String keyword);
 Optional<Booking> findBooking(int id);
 void addBooking(Booking value);
 boolean updateBooking(Booking value);
 boolean deleteBooking(int id);
}
