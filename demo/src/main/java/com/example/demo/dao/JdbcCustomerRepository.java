package com.example.demo.dao;
import com.example.demo.model.Customer;
import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
@Repository @Profile("!memory")
public class JdbcCustomerRepository implements CustomerRepository {
 private final JdbcTemplate jdbc;
 private static final RowMapper<Customer> ROW=(rs,n)->new Customer(rs.getLong("CustomerID"),rs.getString("DisplayName"),rs.getString("Email"),rs.getString("PasswordHash"));
 public JdbcCustomerRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 public Optional<Customer> findByEmail(String email) { return jdbc.query("SELECT * FROM Customers WHERE Email=?",ROW,email).stream().findFirst(); }
 public Optional<Customer> findById(long id) { return jdbc.query("SELECT * FROM Customers WHERE CustomerID=?",ROW,id).stream().findFirst(); }
 public void create(String name,String email,String hash) { jdbc.update("INSERT INTO Customers(DisplayName,Email,PasswordHash) VALUES(?,?,?)",name,email,hash); }
}

