package com.example.bookingsapi.web;

import java.util.List;
import java.util.Map;

public class InvalidInput extends RuntimeException {
    private final List<Map<String, Object>> errors;

    public InvalidInput(List<Map<String, Object>> errors) {
        super("Invalid input");
        this.errors = errors;
    }

    public List<Map<String, Object>> getErrors() { return errors; }
}
