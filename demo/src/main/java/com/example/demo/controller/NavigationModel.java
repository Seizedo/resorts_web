package com.example.demo.controller;
import com.example.demo.security.TravelPrincipal;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@ControllerAdvice
public class NavigationModel {
 @ModelAttribute("signedIn") public boolean signedIn(Authentication a){return a!=null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);}
 @ModelAttribute("admin") public boolean admin(Authentication a){return a!=null && a.getAuthorities().stream().anyMatch(g->g.getAuthority().equals("ROLE_ADMIN"));}
 @ModelAttribute("displayName") public String displayName(Authentication a){return a!=null && a.getPrincipal() instanceof TravelPrincipal p?p.getDisplayName():a==null?"":a.getName();}
}

