package com.example.demo.controller;
import com.example.demo.model.Booking;
import com.example.demo.model.BookingStatus;
import com.example.demo.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/bookings")
public class BookingController {
 private final CatalogService service;
 public BookingController(CatalogService service) { this.service=service; }
 @InitBinder("bookingForm") void bind(WebDataBinder binder) { binder.setAllowedFields("id","touristName","contactInfo","tourId","status","guests","note"); }
 private String page(Model model, Booking form, String keyword) {
  model.addAttribute("bookingForm",form);
  model.addAttribute("bookings",service.listBookings(keyword));
  model.addAttribute("keyword",keyword==null?"":keyword);
  model.addAttribute("tourOptions",service.listTours("")); model.addAttribute("statusOptions",BookingStatus.values());
  return "admin/bookings";
 }
 @GetMapping({"","/search"}) public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(required=false) Integer edit, Model model) {
  return page(model,edit==null?new Booking():service.getBooking(edit),keyword);
 }
 @PostMapping("/add") public String add(@Valid @ModelAttribute("bookingForm") Booking value, BindingResult errors, Model model, RedirectAttributes redirect) {
  value.setId(0);
  if(errors.hasErrors()) return page(model,value,"");
  service.addBooking(value); redirect.addFlashAttribute("message","Запис додано"); return "redirect:/admin/bookings";
 }
 @PostMapping("/update") public String update(@Valid @ModelAttribute("bookingForm") Booking value, BindingResult errors, Model model, RedirectAttributes redirect) {
  if(errors.hasErrors()) return page(model,value,"");
  service.updateBooking(value); redirect.addFlashAttribute("message","Запис оновлено"); return "redirect:/admin/bookings";
 }
 @PostMapping("/delete") public String delete(@RequestParam int id, RedirectAttributes redirect) {
  service.deleteBooking(id); redirect.addFlashAttribute("message","Запис видалено"); return "redirect:/admin/bookings";
 }
}
