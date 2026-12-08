package com.example.demo.model;
import jakarta.validation.constraints.*;
public class BookingForm {
 @Min(value=1,message="Потрібен хоча б один учасник") @Max(value=8,message="Щонайбільше 8 учасників в одній заявці") private int guests=1;
 @NotBlank(message="Укажіть телефон або електронну пошту для зв’язку") @Size(max=250) private String contactInfo;
 @Size(max=1000) private String note="";
 public int getGuests(){return guests;}public void setGuests(int v){guests=v;}
 public String getContactInfo(){return contactInfo;}public void setContactInfo(String v){contactInfo=v;}
 public String getNote(){return note;}public void setNote(String v){note=v;}
}

