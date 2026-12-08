package com.example.demo;
import com.example.demo.dao.InMemoryDAO;
import com.example.demo.model.Resort;
import java.math.BigDecimal;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class InMemoryDAOTests {
 private Resort resort(String name) { return new Resort(0,name,"Україна","Спа",new BigDecimal("4.5")); }
 @Test void idsAreNeverReusedAndResultsAreDefensiveCopies() {
  var dao=new InMemoryDAO();
  dao.addResort(resort("A")); dao.addResort(resort("B")); dao.addResort(resort("C"));
  dao.deleteResort(2); dao.addResort(resort("D"));
  assertThat(dao.findResorts("")).extracting(Resort::getId).containsExactly(1,3,4);
  dao.findResort(1).orElseThrow().setName("mutated");
  assertThat(dao.findResort(1).orElseThrow().getName()).isEqualTo("A");
 }
 @Test void concurrentAddsKeepAllRecordsAndUniqueIds() throws Exception {
  var dao=new InMemoryDAO();
  try(var pool=Executors.newFixedThreadPool(6)) {
   var jobs=new java.util.ArrayList<Future<?>>();
   for(int i=0;i<100;i++) jobs.add(pool.submit(()->dao.addResort(resort("Test"))));
   for(var job:jobs) job.get();
  }
  assertThat(dao.findResorts("")).hasSize(100).extracting(Resort::getId).doesNotHaveDuplicates();
 }
}
