package com.example.demo.config;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
 @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a->a
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/account/**","/tours/*/book").hasRole("USER")
    .requestMatchers("/css/**","/js/**","/images/**","/favicon.ico","/actuator/health","/error").permitAll()
    .requestMatchers(HttpMethod.GET,"/","/tours","/tours/**","/destinations","/about","/login","/register").permitAll()
    .requestMatchers(HttpMethod.POST,"/register").permitAll()
    .anyRequest().authenticated())
   .formLogin(f->f.loginPage("/login").successHandler((request,response,authentication)-> {
      boolean admin=authentication.getAuthorities().stream().anyMatch(g->g.getAuthority().equals("ROLE_ADMIN"));
      var handler=new SavedRequestAwareAuthenticationSuccessHandler();
      handler.setDefaultTargetUrl(admin?"/admin/resorts":"/account");
      handler.setAlwaysUseDefaultTargetUrl(admin);
      handler.onAuthenticationSuccess(request,response,authentication);
    }).permitAll())
   .logout(l->l.logoutSuccessUrl("/?logout"))
   .build();
 }
}

