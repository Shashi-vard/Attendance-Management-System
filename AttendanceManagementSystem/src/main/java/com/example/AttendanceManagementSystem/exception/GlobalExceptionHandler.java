package com.example.AttendanceManagementSystem.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleResponseStatusException(
	        ResponseStatusException ex) {

	    Map<String, Object> response = new LinkedHashMap<>();

	    response.put("status", ex.getStatusCode().value());
	    response.put("message", ex.getReason());

	    return new ResponseEntity<>(response, ex.getStatusCode());
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {

	    Map<String, Object> response = new LinkedHashMap<>();

	    response.put("status", 500);
	    response.put("message", "Internal Server Error");

	    return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	
//	Why LinkedHashMap?
//	It stores the response as key-value pairs and maintains insertion order.
//	Therefore, status appears before message in the JSON response.

}
