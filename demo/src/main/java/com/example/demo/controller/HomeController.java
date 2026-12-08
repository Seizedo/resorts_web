package com.example.demo.controller;
import com.example.demo.model.*;
import com.example.demo.service.PublicCatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
@Controller
public class HomeController {
 private final PublicCatalogService catalog;
 public HomeController(PublicCatalogService catalog){this.catalog=catalog;}
 @ModelAttribute("destinations") public java.util.List<String> destinations(){return catalog.destinations();}
 @GetMapping("/") public String home(Model model){model.addAttribute("featured",catalog.featured());model.addAttribute("tourCount",catalog.catalog(new TourFilter()).size());return "public/home";}
 @GetMapping({"/tours","/tours/search"}) public String tours(@Valid @ModelAttribute("filter") TourFilter filter,BindingResult errors,Model model){model.addAttribute("tours",errors.hasErrors()?java.util.List.of():catalog.catalog(filter));return "public/catalog";}
 @GetMapping("/tours/{id}") public String detail(@PathVariable int id,Model model){model.addAttribute("trip",catalog.detail(id));model.addAttribute("related",catalog.featured().stream().filter(v->v.getTour().getId()!=id).limit(2).toList());return "public/tour";}
 @GetMapping("/destinations") public String destinations(Model model){var unique=new java.util.LinkedHashMap<String,TourView>();catalog.catalog(new TourFilter()).forEach(v->unique.putIfAbsent(v.getResort().getLocation(),v));model.addAttribute("destinationTrips",unique.values());return "public/destinations";}
 @GetMapping("/about") public String about(){return "public/about";}
}

