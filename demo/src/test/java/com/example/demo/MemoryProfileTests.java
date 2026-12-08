package com.example.demo;
import com.example.demo.dao.IMyDAO;
import com.example.demo.dao.InMemoryDAO;
import com.example.demo.model.Resort;
import com.example.demo.service.CatalogService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @ActiveProfiles("memory")
class MemoryProfileTests {
 @Autowired IMyDAO dao;
 @Autowired CatalogService service;
 @Test void selectsMemoryRepositoryAndServiceWorksWithoutDatabase() {
  assertThat(dao).isInstanceOf(InMemoryDAO.class);
  service.addResort(new Resort(0,"Memory test","Україна","Спа",new BigDecimal("4.5")));
  assertThat(service.listResorts("Memory test")).hasSize(1);
 }
}
