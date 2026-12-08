package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.service.CatalogService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest @AutoConfigureMockMvc
@WithMockUser(roles="ADMIN")
class CatalogIntegrationTests {
 @Autowired MockMvc mvc;
 @Autowired CatalogService service;
 @Autowired JdbcTemplate jdbc;
 @BeforeEach void clean() {
  for(String table : new String[]{"Bookings","Tours","Services","Resorts"}) jdbc.update("DELETE FROM "+table);
 }
 private int resort() {
  service.addResort(new Resort(0,"Карпати","Україна","Гірський",new BigDecimal("4.5")));
  return service.listResorts("").getFirst().getId();
 }
 private int tour(int resortId) {
  service.addTour(new Tour(0,"Тиждень у горах",new BigDecimal("1234.50"),LocalDate.of(2027,1,1),LocalDate.of(2027,1,7),resortId));
  return service.listTours("").getFirst().getId();
 }
 @Test void rendersAllPagesWithRealTemplatesAndNonemptyModels() throws Exception {
  int r=resort(),t=tour(r);
  service.addService(new Service(0,"Спа","Відпочинок",r));
  service.addBooking(new Booking(0,"Олена","olena@example.test",t,BookingStatus.CONFIRMED));
  for(String page : new String[]{"resorts","services","tours","bookings"}) {
   mvc.perform(get("/admin/"+page)).andExpect(status().isOk()).andExpect(view().name("admin/"+page))
    .andExpect(content().contentTypeCompatibleWith("text/html")).andExpect(content().string(containsString("Редагувати")))
    .andExpect(content().string(containsString("_csrf")));
  }
 }
 @Test void resortCrudAndLiteralSearch() throws Exception {
  mvc.perform(post("/admin/resorts/add").with(csrf()).param("name","Карпати_100%").param("location","Україна").param("type","Гірський").param("rating","4.5"))
   .andExpect(status().is3xxRedirection()).andExpect(flash().attribute("message","Запис додано"));
  int id=service.listResorts("").getFirst().getId();
  mvc.perform(get("/admin/resorts/search").param("keyword","100%")).andExpect(status().isOk()).andExpect(content().string(containsString("Карпати_100%")));
  mvc.perform(post("/admin/resorts/update").with(csrf()).param("id",""+id).param("name","Оновлений").param("location","Львів").param("type","Спа").param("rating","5.0"))
   .andExpect(status().is3xxRedirection());
  assertThat(service.getResort(id).getName()).isEqualTo("Оновлений");
  mvc.perform(post("/admin/resorts/delete").with(csrf()).param("id",""+id)).andExpect(status().is3xxRedirection());
  assertThat(service.listResorts("")).isEmpty();
 }
 @Test void tourAndBookingCrudMatchFormContracts() throws Exception {
  int r=resort();
  mvc.perform(post("/admin/tours/add").with(csrf()).param("name","Тур").param("price","1234.50").param("startDate","2027-01-01").param("endDate","2027-01-07").param("resortId",""+r))
   .andExpect(status().is3xxRedirection());
  int t=service.listTours("").getFirst().getId();
  assertThat(service.getTour(t).getPrice()).isEqualByComparingTo("1234.50");
  mvc.perform(post("/admin/tours/update").with(csrf()).param("id",""+t).param("name","Тур оновлено").param("price","999.00").param("startDate","2027-02-01").param("endDate","2027-02-07").param("resortId",""+r))
   .andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/tours/search").param("keyword","оновлено")).andExpect(status().isOk()).andExpect(content().string(containsString("Тур оновлено")));
  mvc.perform(post("/admin/bookings/add").with(csrf()).param("touristName","Олена").param("contactInfo","olena@example.test").param("tourId",""+t).param("status","PENDING"))
   .andExpect(status().is3xxRedirection());
  int b=service.listBookings("").getFirst().getId();
  mvc.perform(post("/admin/bookings/update").with(csrf()).param("id",""+b).param("touristName","Олена").param("contactInfo","olena@example.test").param("tourId",""+t).param("status","CONFIRMED"))
   .andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/bookings/search").param("keyword","Олена")).andExpect(status().isOk()).andExpect(content().string(containsString("Підтверджено")));
  mvc.perform(post("/admin/bookings/delete").with(csrf()).param("id",""+b)).andExpect(status().is3xxRedirection());
  mvc.perform(post("/admin/tours/delete").with(csrf()).param("id",""+t)).andExpect(status().is3xxRedirection());
 }
 @Test void serviceCrudMatchesTemplateName() throws Exception {
  int r=resort();
  mvc.perform(post("/admin/services/add").with(csrf()).param("name","Спа").param("description","Масаж").param("resortId",""+r)).andExpect(status().is3xxRedirection());
  int id=service.listServices("").getFirst().getId();
  mvc.perform(post("/admin/services/update").with(csrf()).param("id",""+id).param("name","Басейн").param("description","Плавання").param("resortId",""+r)).andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/services/search").param("keyword","Басейн")).andExpect(view().name("admin/services")).andExpect(content().string(containsString("Плавання")));
  mvc.perform(post("/admin/services/delete").with(csrf()).param("id",""+id)).andExpect(status().is3xxRedirection());
 }
 @Test void rejectsBadDatesPriceAndStatusWithoutWrites() throws Exception {
  int r=resort();
  mvc.perform(post("/admin/tours/add").with(csrf()).param("name","Тур").param("price","-1").param("startDate","2027-02-07").param("endDate","2027-02-01").param("resortId",""+r))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("tourForm","price","dateRangeValid"));
  mvc.perform(post("/admin/tours/add").with(csrf()).param("name","Тур").param("price","10").param("startDate","bad-date").param("endDate","2027-02-01").param("resortId",""+r))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("tourForm","startDate"));
  int t=tour(r);
  mvc.perform(post("/admin/bookings/add").with(csrf()).param("touristName","Олена").param("contactInfo","test").param("tourId",""+t).param("status","UNKNOWN"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("bookingForm","status"));
  assertThat(service.listBookings("")).isEmpty();
  assertThat(service.listTours("")).hasSize(1);
 }
 @Test void rejectsWhitespaceNameAndOutOfRangeRating() throws Exception {
  mvc.perform(post("/admin/resorts/add").with(csrf()).param("name","   ").param("location","Місто").param("type","Спа").param("rating","6"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("resortForm","name","rating"));
  assertThat(service.listResorts("")).isEmpty();
 }
 @Test void missingIdsAndRelationshipsHaveMeaningfulErrors() throws Exception {
  mvc.perform(post("/admin/resorts/delete").with(csrf()).param("id","999999")).andExpect(status().isNotFound());
  mvc.perform(post("/admin/services/add").with(csrf()).param("name","Спа").param("description","Масаж").param("resortId","999999")).andExpect(status().isNotFound());
  int r=resort(),t=tour(r);
  mvc.perform(post("/admin/resorts/delete").with(csrf()).param("id",""+r)).andExpect(status().isConflict());
  service.addBooking(new Booking(0,"Олена","test",t,BookingStatus.PENDING));
  mvc.perform(post("/admin/tours/delete").with(csrf()).param("id",""+t)).andExpect(status().isConflict());
  assertThat(service.listTours("")).hasSize(1);
 }
 @Test void editFormIncludesStoredValuesAndNoopUpdateSucceeds() throws Exception {
  int r=resort();
  mvc.perform(get("/admin/resorts").param("edit",""+r)).andExpect(status().isOk()).andExpect(content().string(containsString("Карпати")));
  mvc.perform(post("/admin/resorts/update").with(csrf()).param("id",""+r).param("name","Карпати").param("location","Україна").param("type","Гірський").param("rating","4.5")).andExpect(status().is3xxRedirection());
 }
 @Test void csrfAndAuthenticationProtectMutations() throws Exception {
  mvc.perform(post("/admin/resorts/delete").param("id","1")).andExpect(status().isForbidden());
  mvc.perform(get("/admin/bookings").with(anonymous())).andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/bookings").with(user("viewer").roles("VIEWER"))).andExpect(status().isForbidden());
  mvc.perform(get("/actuator/health").with(anonymous())).andExpect(status().isOk());
 }
 @Test void homeAndFlashMessageWork() throws Exception {
  mvc.perform(get("/")).andExpect(status().isOk());
  mvc.perform(get("/admin/resorts").flashAttr("message","Запис додано")).andExpect(content().string(containsString("Запис додано")));
 }
}
