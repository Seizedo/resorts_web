package com.example.demo.controller;
import com.example.demo.service.BusinessException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.*;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import jakarta.servlet.http.HttpServletResponse;
@ControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 private String error(HttpServletResponse response, Model model, HttpStatus status, String text) { response.setStatus(status.value()); model.addAttribute("errorMessage",text); model.addAttribute("status",status.value()); return "error"; }
 @ExceptionHandler(BusinessException.class) public String business(BusinessException e,HttpServletResponse r,Model m) { return error(r,m,e.getStatus(),e.getMessage()); }
 @ExceptionHandler(DataIntegrityViolationException.class) public String conflict(DataIntegrityViolationException e,HttpServletResponse r,Model m) { log.warn("Data integrity conflict",e); return error(r,m,HttpStatus.CONFLICT,"Зміна суперечить зв’язкам або обмеженням даних. Оновіть сторінку та перевірте залежні записи."); }
 @ExceptionHandler(DataAccessException.class) public String database(DataAccessException e,HttpServletResponse r,Model m) { log.error("Database operation failed",e); return error(r,m,HttpStatus.SERVICE_UNAVAILABLE,"База даних тимчасово недоступна. Спробуйте пізніше."); }
 @ExceptionHandler({ConstraintViolationException.class,MethodArgumentTypeMismatchException.class,MissingServletRequestParameterException.class}) public String invalid(Exception e,HttpServletResponse r,Model m) { return error(r,m,HttpStatus.BAD_REQUEST,"Некоректні або відсутні дані запиту. Перевірте форму."); }
}
