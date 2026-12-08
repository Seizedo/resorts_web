package com.example.demo.security;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.AuthorityUtils;
public class TravelPrincipal extends User {
 private final Long customerId;
 private final String displayName;
 public TravelPrincipal(Long id,String name,String username,String hash,String role) { super(username,hash,AuthorityUtils.createAuthorityList("ROLE_"+role));customerId=id;displayName=name; }
 public Long getCustomerId(){return customerId;}
 public String getDisplayName(){return displayName;}
}

