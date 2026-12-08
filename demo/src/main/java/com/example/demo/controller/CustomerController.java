package com.example.demo.controller;
import com.example.demo.model.*;
import com.example.demo.security.TravelPrincipal;
import com.example.demo.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
@Controller
public class CustomerController {
 private final PublicCatalogService catalog;
 private final CustomerBookingService bookings;
 public CustomerController(PublicCatalogService catalog,CustomerBookingService bookings){this.catalog=catalog;this.bookings=bookings;}
 @InitBinder("bookingForm") void bind(WebDataBinder binder){binder.setAllowedFields("guests","contactInfo","note");}
 @GetMapping("/tours/{id}/book") public String book(@PathVariable int id,@AuthenticationPrincipal TravelPrincipal user,Model model){
  BookingForm form=new BookingForm();form.setContactInfo(user.getUsername());model.addAttribute("bookingForm",form);model.addAttribute("trip",catalog.detail(id));return "public/booking";
 }
 @PostMapping("/tours/{id}/book") public String book(@PathVariable int id,@AuthenticationPrincipal TravelPrincipal user,@Valid @ModelAttribute("bookingForm") BookingForm form,BindingResult errors,Model model,RedirectAttributes redirect){
  if(errors.hasErrors()){model.addAttribute("trip",catalog.detail(id));return "public/booking";}
  bookings.book(user.getCustomerId(),id,form);redirect.addFlashAttribute("message","Заявку надіслано! За її статусом можна стежити тут.");return "redirect:/account";
 }
 @GetMapping("/account") public String account(@AuthenticationPrincipal TravelPrincipal user,Model model){
  var own=bookings.ownBookings(user.getCustomerId());var trips=new HashMap<Integer,TourView>();own.forEach(b->trips.computeIfAbsent(b.getTourId(),catalog::historical));
  model.addAttribute("bookings",own);model.addAttribute("bookingTrips",trips);model.addAttribute("activeCount",own.stream().filter(b->b.getStatus()!=BookingStatus.CANCELLED).count());model.addAttribute("customerEmail",user.getUsername());return "public/account";
 }
 @PostMapping("/account/bookings/{id}/cancel") public String cancel(@PathVariable int id,@AuthenticationPrincipal TravelPrincipal user,RedirectAttributes redirect){bookings.cancel(user.getCustomerId(),id);redirect.addFlashAttribute("message","Бронювання скасовано. Місця знову доступні в каталозі.");return "redirect:/account";}
}

