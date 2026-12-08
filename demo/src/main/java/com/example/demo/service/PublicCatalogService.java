package com.example.demo.service;
import com.example.demo.dao.IMyDAO;
import com.example.demo.model.*;
import java.util.*;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional(readOnly=true)
public class PublicCatalogService {
 private final IMyDAO dao;
 public PublicCatalogService(IMyDAO dao){this.dao=dao;}
 private List<TourView> visible(){
  var resorts=new HashMap<Integer,Resort>();dao.findResorts("").forEach(v->resorts.put(v.getId(),v));
  var occupied=new HashMap<Integer,Integer>();dao.findBookings("").stream().filter(b->b.getStatus()!=BookingStatus.CANCELLED).forEach(b->occupied.merge(b.getTourId(),b.getGuests(),Integer::sum));
  return dao.findTours("").stream().filter(t->t.isPublished()&&!t.getStartDate().isBefore(LocalDate.now())&&resorts.containsKey(t.getResortId())).map(t->new TourView(t,resorts.get(t.getResortId()),t.getCapacity()-occupied.getOrDefault(t.getId(),0))).toList();
 }
 public List<TourView> catalog(TourFilter f){
  String q=f.getQ()==null?"":f.getQ().strip().toLowerCase(Locale.ROOT);
  var comparator="priceAsc".equals(f.getSort())?Comparator.comparing((TourView v)->v.getTour().getPrice()):"priceDesc".equals(f.getSort())?Comparator.comparing((TourView v)->v.getTour().getPrice()).reversed():Comparator.comparing((TourView v)->v.getTour().getStartDate());
  return visible().stream().filter(v->q.isBlank()||(v.getTour().getName()+" "+v.getResort().getLocation()).toLowerCase(Locale.ROOT).contains(q))
   .filter(v->f.getCategory()==null||f.getCategory().isBlank()||v.getTour().getCategory().equals(f.getCategory()))
   .filter(v->f.getDestination()==null||f.getDestination().isBlank()||v.getResort().getLocation().equals(f.getDestination()))
   .filter(v->f.getMaxPrice()==null||v.getTour().getPrice().compareTo(f.getMaxPrice())<=0)
   .filter(v->f.getDepartureFrom()==null||!v.getTour().getStartDate().isBefore(f.getDepartureFrom())).sorted(comparator).toList();
 }
 public List<String> destinations(){return visible().stream().map(v->v.getResort().getLocation()).distinct().sorted().toList();}
 public List<TourView> featured(){return catalog(new TourFilter()).stream().limit(3).toList();}
 public TourView detail(int id){return visible().stream().filter(v->v.getTour().getId()==id).findFirst().orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Цей тур недоступний. Перегляньте інші подорожі в каталозі."));}
 public TourView historical(int id){Tour t=dao.findTour(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Тур не знайдено"));return new TourView(t,dao.findResort(t.getResortId()).orElseThrow(),0);}
}

