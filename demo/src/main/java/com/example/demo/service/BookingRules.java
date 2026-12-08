package com.example.demo.service;
import com.example.demo.dao.IMyDAO;
import com.example.demo.model.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
@Component
public class BookingRules {
 private final IMyDAO dao;
 public BookingRules(IMyDAO dao){this.dao=dao;}
 public Tour lockTour(int id){return dao.lockTour(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Тур не знайдено"));}
 public List<Booking> lockedBookings(int tourId){return dao.lockTourBookings(tourId);}
 public int occupied(List<Booking> bookings,int exceptId){return bookings.stream().filter(b->b.getId()!=exceptId && b.getStatus()!=BookingStatus.CANCELLED).mapToInt(Booking::getGuests).sum();}
 public void ensureCapacity(Tour tour,Booking value,List<Booking> bookings){if(value.getStatus()!=BookingStatus.CANCELLED && occupied(bookings,value.getId())+value.getGuests()>tour.getCapacity()) throw new BusinessException(HttpStatus.CONFLICT,"У цій групі недостатньо вільних місць. Оберіть менше учасників або інший тур.");}
}

