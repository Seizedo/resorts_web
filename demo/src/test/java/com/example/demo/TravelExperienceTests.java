package com.example.demo;

import com.example.demo.dao.*;
import com.example.demo.model.*;
import com.example.demo.service.*;
import com.example.demo.security.TravelPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class TravelExperienceTests {
 @Autowired MockMvc mvc;
 @Autowired CatalogService admin;
 @Autowired PublicCatalogService catalog;
 @Autowired AccountService accounts;
 @Autowired CustomerRepository customers;
 @Autowired CustomerBookingService bookingService;
 @Autowired IMyDAO dao;
 @Autowired JdbcTemplate jdbc;

 @BeforeEach void clean(){for(String table:new String[]{"Bookings","Tours","Services","Resorts","Customers"})jdbc.update("DELETE FROM "+table);}
 private RegistrationForm registration(String email){var f=new RegistrationForm();f.setDisplayName("Анна");f.setEmail(email);f.setPassword("Strong-test-password-42");f.setConfirmPassword("Strong-test-password-42");return f;}
 private TravelPrincipal customer(String email){accounts.register(registration(email));return (TravelPrincipal)accounts.loadUserByUsername(email);}
 private int tour(String name,String destination,String category,String price,int capacity,boolean published){
  admin.addResort(new Resort(0,name,destination,category,new BigDecimal("4.5")));
  int resort=admin.listResorts(name).getFirst().getId();
  var t=new Tour(0,name,new BigDecimal(price),LocalDate.now().plusDays(30),LocalDate.now().plusDays(35),resort);
  t.setCategory(category);t.setDescription("Подробное описание маршрута.\n\nВторая часть программы.");t.setPublished(published);t.setCapacity(capacity);admin.addTour(t);
  return admin.listTours(name).getFirst().getId();
 }
 private BookingForm booking(int guests){var f=new BookingForm();f.setGuests(guests);f.setContactInfo("anna@example.test");return f;}
 private void reserve(TravelPrincipal user,int tour,int guests){bookingService.book(user.getCustomerId(),tour,booking(guests));}

 @Test void publicPagesRenderWithoutAuthenticationAndWithPopulatedCatalog() throws Exception {
  int t=tour("Доломіти","Італія","Гори","30000",12,true);
  for(String p:new String[]{"/","/tours","/tours/"+t,"/destinations","/about","/login","/register"})
   mvc.perform(get(p)).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/html"));
  mvc.perform(get("/")).andExpect(content().string(containsString("Доломіти"))).andExpect(content().string(not(containsString("Панель адміністратора"))));
 }
 @Test void ukrainianLocaleCoversPagesDatesAndValidation() throws Exception {
  mvc.perform(get("/register").header("Accept-Language","en-US"))
   .andExpect(content().string(containsString("lang=\"uk\"")))
   .andExpect(content().string(containsString("Електронна пошта")));
  mvc.perform(post("/register").with(csrf()).header("Accept-Language","en-US")
   .param("displayName","x".repeat(101)).param("email","locale@example.test")
   .param("password","Strong-test-password-42").param("confirmPassword","Strong-test-password-42"))
   .andExpect(status().isOk()).andExpect(content().string(containsString("Довжина має бути від 0 до 100 символів.")));
  var t=new Tour(0,"Тест",BigDecimal.ONE,LocalDate.of(2027,1,1),LocalDate.of(2027,1,3),1);
  var trip=new TourView(t,null,12);
  assertThat(trip.getDurationLabel()).isEqualTo("3 дні");
  assertThat(trip.getDates()).contains("січ");
 }
 @Test void publicCatalogFiltersSortAndHidesUnpublishedTours() throws Exception {
  tour("Море","Італія","Море","10000",12,true);
  tour("Горный маршрут","Італія","Гори","20000",12,true);
  tour("Секретный черновик","Ісландія","Природа","5000",12,false);
  mvc.perform(get("/tours").param("category","Море").param("destination","Італія").param("maxPrice","15000"))
   .andExpect(status().isOk()).andExpect(content().string(containsString("/images/mountains.png"))).andExpect(content().string(not(containsString("Горный маршрут"))))
   .andExpect(content().string(not(containsString("Секретный черновик"))));
  var filter=new TourFilter();filter.setSort("priceDesc");assertThat(catalog.catalog(filter)).extracting(v->v.getTour().getPrice()).containsExactly(new BigDecimal("20000.00"),new BigDecimal("10000.00"));
  mvc.perform(get("/tours").param("departureFrom","not-a-date")).andExpect(status().isOk()).andExpect(content().string(containsString("Перевірте значення фільтрів")));
 }
 @Test void hiddenAndPastToursCannotBeViewedOrBooked() throws Exception {
  int hidden=tour("Черновик","Італія","Гори","100",12,false);
  mvc.perform(get("/tours/"+hidden)).andExpect(status().isNotFound());
  var user=customer("past@example.test");
  mvc.perform(post("/tours/"+hidden+"/book").with(user(user)).with(csrf()).param("guests","1").param("contactInfo","test")).andExpect(status().isConflict());
  int past=tour("Прошедший","Італія","Гори","100",12,true);var t=admin.getTour(past);t.setStartDate(LocalDate.now().minusDays(5));t.setEndDate(LocalDate.now().minusDays(1));admin.updateTour(t);
  mvc.perform(get("/tours/"+past)).andExpect(status().isNotFound());
 }
 @Test void registrationPersistsNormalizedEmailAndOnlyPasswordHash() throws Exception {
  mvc.perform(post("/register").with(csrf()).param("displayName","Анна").param("email","ANNA@Example.test").param("password","Strong-test-password-42").param("confirmPassword","Strong-test-password-42").param("role","ADMIN"))
   .andExpect(redirectedUrl("/login?registered"));
  var c=customers.findByEmail("anna@example.test").orElseThrow();assertThat(c.passwordHash()).startsWith("$2").doesNotContain("Strong-test");
  var user=(TravelPrincipal)accounts.loadUserByUsername("ANNA@EXAMPLE.TEST");assertThat(user.getAuthorities()).extracting(a->a.getAuthority()).containsExactly("ROLE_USER");
 }
 @Test void duplicateEmailAndInvalidRegistrationRenderClearErrors() throws Exception {
  customer("anna@example.test");
  mvc.perform(post("/register").with(csrf()).param("displayName","Анна").param("email","ANNA@example.test").param("password","Strong-test-password-42").param("confirmPassword","Strong-test-password-42"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("registrationForm","email")).andExpect(content().string(containsString("вже зареєстровано")));
  mvc.perform(post("/register").with(csrf()).param("displayName"," ").param("email","wrong").param("password","short").param("confirmPassword","different"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("registrationForm","displayName","email","password","passwordsMatch"));
  String longUnicode="я".repeat(40);
  mvc.perform(post("/register").with(csrf()).param("displayName","Анна").param("email","unicode@example.test").param("password",longUnicode).param("confirmPassword",longUnicode))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("registrationForm","passwordBytesValid"));
 }
 @Test void realFormLoginWorksForBothRolesAndBadPasswordIsRejected() throws Exception {
  customer("anna@example.test");
  var result=mvc.perform(post("/login").with(csrf()).param("username","anna@example.test").param("password","Strong-test-password-42")).andExpect(redirectedUrl("/account")).andReturn();
  mvc.perform(get("/account").session((MockHttpSession)result.getRequest().getSession(false))).andExpect(status().isOk()).andExpect(content().string(containsString("Анна")));
  mvc.perform(post("/login").with(csrf()).param("username","admin").param("password","test-password-12345")).andExpect(redirectedUrl("/admin/resorts"));
  mvc.perform(post("/login").with(csrf()).param("username","anna@example.test").param("password","wrong")).andExpect(redirectedUrl("/login?error"));
 }
 @Test void anonymousAndUserCannotAccessAdminOrForgeBookingState() throws Exception {
  var user=customer("anna@example.test");
  mvc.perform(get("/admin/tours")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/tours").with(user(user))).andExpect(status().isForbidden());
  mvc.perform(post("/admin/tours/delete").with(user(user)).with(csrf()).param("id","1")).andExpect(status().isForbidden());
  mvc.perform(get("/account")).andExpect(status().is3xxRedirection());
  mvc.perform(post("/register").param("displayName","test")).andExpect(status().isForbidden());
 }
 @Test void savedBookingDestinationSurvivesLogin() throws Exception {
  int t=tour("Путешествие","Італія","Гори","1234.50",12,true);customer("anna@example.test");
  var result=mvc.perform(get("/tours/"+t+"/book")).andExpect(status().is3xxRedirection()).andReturn();
  var session=(MockHttpSession)result.getRequest().getSession(false);
  mvc.perform(post("/login").session(session).with(csrf()).param("username","anna@example.test").param("password","Strong-test-password-42"))
   .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/tours/"+t+"/book*"));
 }
 @Test void bookingUsesOwnerAndServerPriceAndAccountRenders() throws Exception {
  int t=tour("Поездка","Італія","Гори","1234.50",12,true);var user=customer("anna@example.test");
  mvc.perform(get("/tours/"+t+"/book").with(user(user))).andExpect(status().isOk()).andExpect(content().string(containsString("Надіслати заявку")));
  mvc.perform(post("/tours/"+t+"/book").with(user(user)).with(csrf()).param("guests","2").param("contactInfo","anna@example.test").param("note","<script>alert(1)</script>").param("customerId","9999").param("totalPrice","0").param("status","CONFIRMED"))
   .andExpect(redirectedUrl("/account"));
  var b=bookingService.ownBookings(user.getCustomerId()).getFirst();assertThat(b.getTotalPrice()).isEqualByComparingTo("2469.00");assertThat(b.getCustomerId()).isEqualTo(user.getCustomerId());assertThat(b.getStatus()).isEqualTo(BookingStatus.PENDING);
  mvc.perform(get("/account").with(user(user))).andExpect(status().isOk()).andExpect(content().string(containsString("Поездка"))).andExpect(content().string(not(containsString("<script>alert(1)</script>"))));
 }
 @Test void otherCustomerCannotSeeOrCancelAnotherCustomersBooking() throws Exception {
  int t=tour("Личная поездка","Італія","Гори","100",12,true);var one=customer("one@example.test");var two=customer("two@example.test");reserve(one,t,1);
  var b=bookingService.ownBookings(one.getCustomerId()).getFirst();
  mvc.perform(get("/account").with(user(two))).andExpect(content().string(not(containsString("Личная поездка"))));
  mvc.perform(post("/account/bookings/"+b.getId()+"/cancel").with(user(two)).with(csrf())).andExpect(status().isNotFound());
  assertThat(admin.getBooking(b.getId()).getStatus()).isEqualTo(BookingStatus.PENDING);
  mvc.perform(post("/account/bookings/"+b.getId()+"/cancel").with(user(one)).with(csrf())).andExpect(redirectedUrl("/account"));
  assertThat(admin.getBooking(b.getId()).getStatus()).isEqualTo(BookingStatus.CANCELLED);assertThat(catalog.detail(t).getAvailable()).isEqualTo(12);
 }
 @Test void duplicateReservationAndOverbookingAreRejectedAndCancellationReleasesSeats() throws Exception {
  int t=tour("Одно місцьо","Італія","Гори","100",1,true);var one=customer("one@example.test");var two=customer("two@example.test");reserve(one,t,1);
  for(var c:new TravelPrincipal[]{one,two})mvc.perform(post("/tours/"+t+"/book").with(user(c)).with(csrf()).param("guests","1").param("contactInfo","test")).andExpect(status().isConflict());
  bookingService.cancel(one.getCustomerId(),bookingService.ownBookings(one.getCustomerId()).getFirst().getId());reserve(two,t,1);assertThat(catalog.detail(t).getAvailable()).isZero();
 }
 @Test void simultaneousReservationsCannotOversellTheGroup() throws Exception {
  int t=tour("Одна группа","Італія","Гори","100",1,true);var one=customer("one@example.test");var two=customer("two@example.test");
  var gate=new CountDownLatch(1);var results=new java.util.ArrayList<Future<Boolean>>();
  try(var pool=Executors.newFixedThreadPool(2)){
   for(var c:new TravelPrincipal[]{one,two})results.add(pool.submit(()->{gate.await();try{reserve(c,t,1);return true;}catch(BusinessException e){return false;}}));
   gate.countDown();int success=0;for(var result:results)if(result.get(10,TimeUnit.SECONDS))success++;assertThat(success).isEqualTo(1);
  }
  assertThat(dao.findBookings("")).hasSize(1);
 }
 @Test void administratorConfirmationPreservesOwnerAndCapacityCannotShrinkBelowBookings() throws Exception {
  int t=tour("Підтвердження","Італія","Гори","100",4,true);var user=customer("anna@example.test");reserve(user,t,2);var b=bookingService.ownBookings(user.getCustomerId()).getFirst();
  mvc.perform(post("/admin/bookings/update").with(user("admin").roles("ADMIN")).with(csrf()).param("id",""+b.getId()).param("touristName","Анна").param("contactInfo","anna@example.test").param("tourId",""+t).param("status","CONFIRMED").param("guests","2").param("customerId","99999").param("totalPrice","0"))
   .andExpect(redirectedUrl("/admin/bookings"));
  var saved=admin.getBooking(b.getId());assertThat(saved.getCustomerId()).isEqualTo(user.getCustomerId());assertThat(saved.getStatus()).isEqualTo(BookingStatus.CONFIRMED);assertThat(saved.getTotalPrice()).isEqualByComparingTo("200");
  var tour=admin.getTour(t);tour.setCapacity(1);assertThatThrownBy(()->admin.updateTour(tour)).isInstanceOf(BusinessException.class);
 }
 @Test void bookingValidationDoesNotCreatePartialRecords() throws Exception {
  int t=tour("Валидация","Італія","Гори","100",12,true);var user=customer("anna@example.test");
  mvc.perform(post("/tours/"+t+"/book").with(user(user)).with(csrf()).param("guests","9").param("contactInfo"," ")).andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("bookingForm","guests","contactInfo"));
  assertThat(dao.findBookings("")).isEmpty();
 }
 @Test void emptyPublicPagesAndAccountHaveUsefulEmptyStates() throws Exception {
  mvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(containsString("Нові подорожі вже в дорозі")));
  mvc.perform(get("/destinations")).andExpect(status().isOk());
  var user=customer("anna@example.test");mvc.perform(get("/account").with(user(user))).andExpect(status().isOk()).andExpect(content().string(containsString("Враження ще попереду")));
 }
}
