package com.restaurant.exception;
import java.util.*; import org.springframework.dao.DataIntegrityViolationException; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import jakarta.persistence.EntityNotFoundException;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(EntityNotFoundException.class) ResponseEntity<Map<String,Object>> notFound(Exception e){return response(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class}) ResponseEntity<Map<String,Object>> bad(Exception e){String m=e.getMessage(); if(e instanceof MethodArgumentNotValidException x && x.getBindingResult().getFieldError()!=null)m=x.getBindingResult().getFieldError().getDefaultMessage(); return response(HttpStatus.BAD_REQUEST,m);}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<Map<String,Object>> conflict(Exception e){return response(HttpStatus.CONFLICT,"Cannot delete or save this record because of a duplicate value or an existing relationship.");}
 @ExceptionHandler(IllegalStateException.class) ResponseEntity<Map<String,Object>> rule(Exception e){return response(HttpStatus.CONFLICT,e.getMessage());}
 private ResponseEntity<Map<String,Object>> response(HttpStatus s,String message){Map<String,Object> body=new LinkedHashMap<>();body.put("status",s.value());body.put("error",s.getReasonPhrase());body.put("message",message);return ResponseEntity.status(s).body(body);}
}
