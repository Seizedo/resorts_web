package com.example.demo.controller;
import com.example.demo.model.Service;
import com.example.demo.model.BookingStatus;
import com.example.demo.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/services")
public class ServiceController {
 private final CatalogService service;
 public ServiceController(CatalogService service) { this.service=service; }
 @InitBinder("serviceForm") void bind(WebDataBinder binder) { binder.setAllowedFields("id","name","description","resortId"); }
 private String page(Model model, Service form, String keyword) {
  model.addAttribute("serviceForm",form);
  model.addAttribute("services",service.listServices(keyword));
  model.addAttribute("keyword",keyword==null?"":keyword);
  model.addAttribute("resortOptions",service.listResorts(""));
  return "admin/services";
 }
 @GetMapping({"","/search"}) public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(required=false) Integer edit, Model model) {
  return page(model,edit==null?new Service():service.getService(edit),keyword);
 }
 @PostMapping("/add") public String add(@Valid @ModelAttribute("serviceForm") Service value, BindingResult errors, Model model, RedirectAttributes redirect) {
  value.setId(0);
  if(errors.hasErrors()) return page(model,value,"");
  service.addService(value); redirect.addFlashAttribute("message","Запис додано"); return "redirect:/admin/services";
 }
 @PostMapping("/update") public String update(@Valid @ModelAttribute("serviceForm") Service value, BindingResult errors, Model model, RedirectAttributes redirect) {
  if(errors.hasErrors()) return page(model,value,"");
  service.updateService(value); redirect.addFlashAttribute("message","Запис оновлено"); return "redirect:/admin/services";
 }
 @PostMapping("/delete") public String delete(@RequestParam int id, RedirectAttributes redirect) {
  service.deleteService(id); redirect.addFlashAttribute("message","Запис видалено"); return "redirect:/admin/services";
 }
}
