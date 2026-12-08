package com.example.todoapp.application.task.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.ResponseEntity;

@RestControllerAdvice
//REST controller exception handler annotation
public class GlobalExceptionHandler {
    @ExceptionHandler(TaskNotFoundException.class)
    //Informs which exception this method handles
    public ResponseEntity<Map<String,String>> handleTaskNotFound(TaskNotFoundException ex)
    //ResponseEntity = Spring Class representing complete HTTP response, the map is the response body
    //handleTaskNotFound = method returning the HTTP response
    {
        Map<String, String> error = Map.of(
            "error", ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }
}
