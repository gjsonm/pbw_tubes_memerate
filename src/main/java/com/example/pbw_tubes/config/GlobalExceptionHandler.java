package com.example.pbw_tubes.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(value = SecurityException.class)
    public String handleSecurityException() {
        return "redirect:/login";
    }

    @ExceptionHandler(value = IllegalAccessException.class)
    public String handleIllegalAccessException() {
        return "/notauthorized";
    }

}
