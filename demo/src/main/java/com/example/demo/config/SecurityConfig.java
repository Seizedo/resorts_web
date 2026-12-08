package com.example.demo.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
 @Bean UserDetailsService users(@Value("${app.admin.username}") String username,@Value("${app.admin.password}") String password,PasswordEncoder encoder) {
  if(username.isBlank() || password.length()<12) throw new IllegalArgumentException("Set APP_ADMIN_USER and APP_ADMIN_PASSWORD (at least 12 characters)");
  return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("ADMIN").build());
 }
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a->a.requestMatchers("/login","/css/**","/actuator/health","/error").permitAll().anyRequest().hasRole("ADMIN"))
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/resorts",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout"))
   .build();
 }
}
