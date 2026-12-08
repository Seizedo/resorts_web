package com.example.demo.model;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
public class TourView {
 private final Tour tour;
 private final Resort resort;
 private final int available;
 public TourView(Tour tour,Resort resort,int available){this.tour=tour;this.resort=resort;this.available=Math.max(available,0);}
 public Tour getTour(){return tour;}public Resort getResort(){return resort;}public int getAvailable(){return available;}
 public long getDays(){return ChronoUnit.DAYS.between(tour.getStartDate(),tour.getEndDate())+1;}
 public String getDurationLabel(){long days=getDays();long last=days%10,lastTwo=days%100;return days+" "+(last==1&&lastTwo!=11?"день":last>=2&&last<=4&&(lastTwo<12||lastTwo>14)?"дні":"днів");}
 public String getImage(){return "/images/"+tour.getImageKey()+(tour.getImageKey().equals("mountains")?".png":".jpg");}
 public String getDates(){var f=DateTimeFormatter.ofPattern("d MMM",Locale.forLanguageTag("uk"));return tour.getStartDate().format(f)+" — "+tour.getEndDate().format(f);}
 public boolean isBookable(){return tour.isPublished()&&!tour.getStartDate().isBefore(LocalDate.now())&&available>0;}
 public String[] getParagraphs(){return tour.getDescription().isBlank()?new String[]{"Маршрут і подробиці подорожі уточнюються. Залиште заявку, щоб обговорити поїздку."}:tour.getDescription().split("\n\n");}
}

