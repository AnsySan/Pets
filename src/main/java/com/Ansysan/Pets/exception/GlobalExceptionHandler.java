package com.Ansysan.Pets.exception;

import com.Ansysan.Pets.dto.ServerMessageError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ServerMessageError> handleValidation(MethodArgumentNotValidException ex) {
        ServerMessageError error = new ServerMessageError(
                "Bad Request",
                "Проверьте поля запроса",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ServerMessageError> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        ServerMessageError error = new ServerMessageError(
                "Bad Request",
                "Некорректный JSON или тип данных",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ServerMessageError> handleNotFound(NoSuchElementException ex) {
        ServerMessageError error = new ServerMessageError(
                "Not Found",
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServerMessageError> handleUnexpected(Exception ex) {
        ServerMessageError error = new ServerMessageError(
                "Internal Server Error",
                "Произошла внутренняя ошибка сервера",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}