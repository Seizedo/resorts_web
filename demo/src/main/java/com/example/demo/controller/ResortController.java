package com.example.demo.controller;
import com.example.demo.model.Resort;
import com.example.demo.model.BookingStatus;
import com.example.demo.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/resorts")
public class ResortController {
 private final CatalogService service;
 public ResortController(CatalogService service) { this.service=service; }
 @InitBinder("resortForm") void bind(WebDataBinder binder) { binder.setAllowedFields("id","name","location","type","rating"); }
 private String page(Model model, Resort form, String keyword) {
  model.addAttribute("resortForm",form);
  model.addAttribute("resorts",service.listResorts(keyword));
  model.addAttribute("keyword",keyword==null?"":keyword);
  
  return "admin/resorts";
 }
 @GetMapping({"","/search"}) public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(required=false) Integer edit, Model model) {
  return page(model,edit==null?new Resort():service.getResort(edit),keyword);
 }
 @PostMapping("/add") public String add(@Valid @ModelAttribute("resortForm") Resort value, BindingResult errors, Model model, RedirectAttributes redirect) {
  value.setId(0);
  if(errors.hasErrors()) return page(model,value,"");
  service.addResort(value); redirect.addFlashAttribute("message","Запис додано"); return "redirect:/admin/resorts";
 }
 @PostMapping("/update") public String update(@Valid @ModelAttribute("resortForm") Resort value, BindingResult errors, Model model, RedirectAttributes redirect) {
  if(errors.hasErrors()) return page(model,value,"");
  service.updateResort(value); redirect.addFlashAttribute("message","Запис оновлено"); return "redirect:/admin/resorts";
 }
 @PostMapping("/delete") public String delete(@RequestParam int id, RedirectAttributes redirect) {
  service.deleteResort(id); redirect.addFlashAttribute("message","Запис видалено"); return "redirect:/admin/resorts";
 }
}
