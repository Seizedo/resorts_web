package com.example.demo.controller;
import com.example.demo.model.Tour;
import com.example.demo.model.BookingStatus;
import com.example.demo.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/tours")
public class TourController {
 private final CatalogService service;
 public TourController(CatalogService service) { this.service=service; }
 @InitBinder("tourForm") void bind(WebDataBinder binder) { binder.setAllowedFields("id","name","price","startDate","endDate","resortId","description","category","imageKey","capacity","published"); }
 private String page(Model model, Tour form, String keyword) {
  model.addAttribute("tourForm",form);
  model.addAttribute("tours",service.listTours(keyword));
  model.addAttribute("keyword",keyword==null?"":keyword);
  model.addAttribute("resortOptions",service.listResorts(""));
  return "admin/tours";
 }
 @GetMapping({"","/search"}) public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(required=false) Integer edit, Model model) {
  return page(model,edit==null?new Tour():service.getTour(edit),keyword);
 }
 @PostMapping("/add") public String add(@Valid @ModelAttribute("tourForm") Tour value, BindingResult errors, Model model, RedirectAttributes redirect) {
  value.setId(0);
  if(errors.hasErrors()) return page(model,value,"");
  service.addTour(value); redirect.addFlashAttribute("message","Запис додано"); return "redirect:/admin/tours";
 }
 @PostMapping("/update") public String update(@Valid @ModelAttribute("tourForm") Tour value, BindingResult errors, Model model, RedirectAttributes redirect) {
  if(errors.hasErrors()) return page(model,value,"");
  service.updateTour(value); redirect.addFlashAttribute("message","Запис оновлено"); return "redirect:/admin/tours";
 }
 @PostMapping("/delete") public String delete(@RequestParam int id, RedirectAttributes redirect) {
  service.deleteTour(id); redirect.addFlashAttribute("message","Запис видалено"); return "redirect:/admin/tours";
 }
}
