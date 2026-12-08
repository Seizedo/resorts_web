package com.example.demo.service;
import com.example.demo.dao.*;
import com.example.demo.model.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
@Service @Validated @Transactional(readOnly=true)
public class CustomerBookingService {
 private final IMyDAO dao;
 private final CustomerRepository customers;
 private final BookingRules rules;
 public CustomerBookingService(IMyDAO dao,CustomerRepository customers,BookingRules rules){this.dao=dao;this.customers=customers;this.rules=rules;}
 public List<Booking> ownBookings(long customerId){return dao.findCustomerBookings(customerId);}
 @Transactional public synchronized void book(long customerId,int tourId,@Valid BookingForm form){
  Tour tour=rules.lockTour(tourId);
  if(!tour.isPublished()||tour.getStartDate().isBefore(LocalDate.now())) throw new BusinessException(HttpStatus.CONFLICT,"Цей тур більше не доступний для бронювання");
  var existing=rules.lockedBookings(tourId);
  if(existing.stream().anyMatch(b->java.util.Objects.equals(b.getCustomerId(),customerId)&&b.getStatus()!=BookingStatus.CANCELLED)) throw new BusinessException(HttpStatus.CONFLICT,"У вас уже є заявка на цей тур. Вона доступна в особистому кабінеті.");
  Customer c=customers.findById(customerId).orElseThrow(()->new BusinessException(HttpStatus.UNAUTHORIZED,"Увійдіть в обліковий запис повторно"));
  Booking booking=new Booking(0,c.displayName(),form.getContactInfo().strip(),tourId,BookingStatus.PENDING);
  booking.setCustomerId(customerId);booking.setGuests(form.getGuests());booking.setNote(form.getNote());
  booking.setTotalPrice(tour.getPrice().multiply(BigDecimal.valueOf(form.getGuests())));
  rules.ensureCapacity(tour,booking,existing);dao.addBooking(booking);
 }
 @Transactional public synchronized void cancel(long customerId,int bookingId){
  Booking b=dao.findBooking(bookingId).filter(v->java.util.Objects.equals(v.getCustomerId(),customerId)).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Бронювання не знайдено"));
  Tour tour=rules.lockTour(b.getTourId());
  if(!tour.getStartDate().isAfter(LocalDate.now())) throw new BusinessException(HttpStatus.CONFLICT,"Скасування після початку поїздки недоступне");
  Booking latest=rules.lockedBookings(tour.getId()).stream().filter(v->v.getId()==bookingId&&java.util.Objects.equals(v.getCustomerId(),customerId)).findFirst().orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Бронювання не знайдено"));
  if(latest.getStatus()==BookingStatus.CANCELLED)return;
  latest.setStatus(BookingStatus.CANCELLED);dao.updateBooking(latest);
 }
}

