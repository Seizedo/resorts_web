package com.example.demo.service;
import com.example.demo.dao.IMyDAO;
import com.example.demo.model.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.util.*;
@org.springframework.stereotype.Service @Validated @Transactional(readOnly=true)
public class CatalogService {
 private final IMyDAO dao;
 private final BookingRules rules;
 public CatalogService(IMyDAO dao,BookingRules rules) { this.dao=dao;this.rules=rules; }
 private String keyword(String value) { if(value==null) return ""; if(value.length()>150) throw new BusinessException(HttpStatus.BAD_REQUEST,"Пошуковий запит надто довгий"); return value.strip(); }
 public List<Resort> listResorts(String keyword) { return dao.findResorts(keyword(keyword)); }
 public Resort getResort(int id) { return dao.findResort(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Запис №"+id+" не знайдено")); }
 @Transactional public synchronized void addResort(@Valid Resort value) {  dao.addResort(value); }
 @Transactional public synchronized void updateResort(@Valid Resort value) { getResort(value.getId());  if(!dao.updateResort(value)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено"); }
 @Transactional public synchronized void deleteResort(int id) { getResort(id);
 if(dao.findTours("").stream().anyMatch(t->t.getResortId()==id) || dao.findServices("").stream().anyMatch(s->s.getResortId()==id)) throw new BusinessException(HttpStatus.CONFLICT,"Спочатку видаліть тури та послуги цього курорту");
 if(!dao.deleteResort(id)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено");
 }
 public List<Service> listServices(String keyword) { return dao.findServices(keyword(keyword)); }
 public Service getService(int id) { return dao.findService(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Запис №"+id+" не знайдено")); }
 @Transactional public synchronized void addService(@Valid Service value) { getResort(value.getResortId()); dao.addService(value); }
 @Transactional public synchronized void updateService(@Valid Service value) { getService(value.getId()); getResort(value.getResortId()); if(!dao.updateService(value)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено"); }
 @Transactional public synchronized void deleteService(int id) { getService(id);
 
 if(!dao.deleteService(id)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено");
 }
 public List<Tour> listTours(String keyword) { return dao.findTours(keyword(keyword)); }
 public Tour getTour(int id) { return dao.findTour(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Запис №"+id+" не знайдено")); }
 @Transactional public synchronized void addTour(@Valid Tour value) { getResort(value.getResortId()); dao.addTour(value); }
 @Transactional public synchronized void updateTour(@Valid Tour value) { Tour existing=rules.lockTour(value.getId()); getResort(value.getResortId());
 value.setDemo(existing.isDemo());
 if(rules.occupied(rules.lockedBookings(value.getId()),0)>value.getCapacity()) throw new BusinessException(HttpStatus.CONFLICT,"Місткість не може бути меншою за кількість заброньованих місць");
 if(!dao.updateTour(value)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено"); }
 @Transactional public synchronized void deleteTour(int id) { getTour(id);
 if(dao.findBookings("").stream().anyMatch(b->b.getTourId()==id)) throw new BusinessException(HttpStatus.CONFLICT,"Спочатку видаліть бронювання цього туру");
 if(!dao.deleteTour(id)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено");
 }
 public List<Booking> listBookings(String keyword) { return dao.findBookings(keyword(keyword)); }
 public Booking getBooking(int id) { return dao.findBooking(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Запис №"+id+" не знайдено")); }
 @Transactional public synchronized void addBooking(@Valid Booking value) { Tour tour=rules.lockTour(value.getTourId());rules.ensureCapacity(tour,value,rules.lockedBookings(tour.getId()));value.setTotalPrice(tour.getPrice().multiply(java.math.BigDecimal.valueOf(value.getGuests())));dao.addBooking(value); }
 @Transactional public synchronized void updateBooking(@Valid Booking value) { Booking old=getBooking(value.getId());
 if(old.getTourId()!=value.getTourId() && old.getCustomerId()!=null) throw new BusinessException(HttpStatus.CONFLICT,"Тур клієнтської заявки не можна змінити: скасуйте заявку та створіть нову");
 Tour tour=rules.lockTour(value.getTourId());rules.ensureCapacity(tour,value,rules.lockedBookings(tour.getId()));
 value.setCustomerId(old.getCustomerId());value.setCreatedAt(old.getCreatedAt());
 value.setTotalPrice(old.getTourId()==value.getTourId() && old.getGuests()==value.getGuests()?old.getTotalPrice():tour.getPrice().multiply(java.math.BigDecimal.valueOf(value.getGuests())));
 if(!dao.updateBooking(value)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено"); }
 @Transactional public synchronized void deleteBooking(int id) { getBooking(id);
 
 if(!dao.deleteBooking(id)) throw new BusinessException(HttpStatus.NOT_FOUND,"Запис уже видалено");
 }
}
