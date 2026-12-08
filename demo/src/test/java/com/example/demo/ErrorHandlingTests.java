package com.example.demo;
import com.example.demo.controller.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class ErrorHandlingTests {
 @Controller static class BrokenDatabaseController {
  @GetMapping("/probe") String probe() { throw new DataAccessResourceFailureException("private connection detail"); }
 }
 @Test void databaseFailureReturns503WithoutLeakingConnectionDetails() throws Exception {
  var mvc=MockMvcBuilders.standaloneSetup(new BrokenDatabaseController()).setControllerAdvice(new GlobalExceptionHandler()).build();
  mvc.perform(get("/probe")).andExpect(status().isServiceUnavailable()).andExpect(view().name("error"))
   .andExpect(model().attribute("errorMessage","База даних тимчасово недоступна. Спробуйте пізніше."));
 }
}
