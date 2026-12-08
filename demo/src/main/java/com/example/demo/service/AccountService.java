package com.example.demo.service;
import com.example.demo.dao.CustomerRepository;
import com.example.demo.model.RegistrationForm;
import com.example.demo.security.TravelPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import java.util.Locale;
@Service @Validated
public class AccountService implements UserDetailsService {
 private final CustomerRepository customers;
 private final PasswordEncoder encoder;
 private final String adminName,adminHash;
 public AccountService(CustomerRepository customers,PasswordEncoder encoder,@Value("${app.admin.username}") String adminName,@Value("${app.admin.password}") String password) {
  if(adminName.isBlank()||password.length()<12||password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException("Configure a valid admin username and password (12-72 bytes)");
  this.customers=customers;this.encoder=encoder;this.adminName=adminName;adminHash=encoder.encode(password);
 }
 public static String normalizeEmail(String email) { return email.strip().toLowerCase(Locale.ROOT); }
 @Transactional public void register(@Valid RegistrationForm form) {
  String email=normalizeEmail(form.getEmail());
  if(email.equalsIgnoreCase(adminName)||customers.findByEmail(email).isPresent()) throw new org.springframework.dao.DuplicateKeyException("Email already registered");
  customers.create(form.getDisplayName().strip(),email,encoder.encode(form.getPassword()));
 }
 public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
  if(login.equalsIgnoreCase(adminName)) return new TravelPrincipal(null,"Адміністратор",adminName,adminHash,"ADMIN");
  return customers.findByEmail(normalizeEmail(login)).map(c->new TravelPrincipal(c.id(),c.displayName(),c.email(),c.passwordHash(),"USER"))
   .orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
 }
}

