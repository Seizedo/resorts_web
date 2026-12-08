package com.example.demo.dao;
import com.example.demo.model.Customer;
import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DuplicateKeyException;
@Repository @Profile("memory")
public class MemoryCustomerRepository implements CustomerRepository {
 private final Map<Long,Customer> customers=new LinkedHashMap<>();
 private long sequence=1;
 public synchronized Optional<Customer> findByEmail(String email) { return customers.values().stream().filter(c->c.email().equals(email)).findFirst(); }
 public synchronized Optional<Customer> findById(long id) { return Optional.ofNullable(customers.get(id)); }
 public synchronized void create(String name,String email,String hash) { if(findByEmail(email).isPresent()) throw new DuplicateKeyException("Email already registered"); long id=sequence++;customers.put(id,new Customer(id,name,email,hash)); }
}

