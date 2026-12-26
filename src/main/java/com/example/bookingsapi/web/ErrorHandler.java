package com.example.bookingsapi.web;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ErrorHandler {
    @ExceptionHandler
    ResponseEntity<Object> known(ApiException e) {
        return answer(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler
    ResponseEntity<Object> invalid(InvalidInput e) {
        return answer(422, e.getErrors());
    }

    @ExceptionHandler
    ResponseEntity<Object> unreadable(HttpMessageNotReadableException e) {
        return answer(422, List.of(Map.of("type", "json_invalid", "loc", List.of("body", 0), "msg", "JSON decode error")));
    }

    @ExceptionHandler
    ResponseEntity<Object> unknownAddress(NoResourceFoundException e) {
        return answer(404, "Not Found");
    }

    @ExceptionHandler
    ResponseEntity<Object> wrongMethod(HttpRequestMethodNotSupportedException e) {
        return answer(405, "Method Not Allowed");
    }

    private static ResponseEntity<Object> answer(int status, Object detail) {
        return ResponseEntity.status(status).body(Map.of("detail", detail));
    }
}
