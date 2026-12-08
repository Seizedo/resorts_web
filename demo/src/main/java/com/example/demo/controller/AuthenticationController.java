package com.example.demo.controller;
import com.example.demo.model.RegistrationForm;
import com.example.demo.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
@Controller
public class AuthenticationController {
 private final AccountService accounts;
 public AuthenticationController(AccountService accounts){this.accounts=accounts;}
 @InitBinder("registrationForm") void bind(WebDataBinder binder){binder.setAllowedFields("displayName","email","password","confirmPassword");}
 @GetMapping("/login") public String login(){return "public/login";}
 @GetMapping("/register") public String register(Model model){model.addAttribute("registrationForm",new RegistrationForm());return "public/register";}
 @PostMapping("/register") public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,BindingResult errors){
  if(errors.hasErrors()) return "public/register";
  try { accounts.register(form); } catch(DuplicateKeyException e) { errors.rejectValue("email","duplicate","Цю електронну адресу вже зареєстровано. Увійдіть в обліковий запис.");return "public/register"; }
  return "redirect:/login?registered";
 }
}

