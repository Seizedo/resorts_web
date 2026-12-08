package com.example.demo.dao;
import com.example.demo.model.Customer;
import java.util.Optional;
public interface CustomerRepository {
 Optional<Customer> findByEmail(String email);
 Optional<Customer> findById(long id);
 void create(String displayName,String email,String passwordHash);
}

