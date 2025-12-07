package com.shery.digiledger.exception;

import java.nio.file.AccessDeniedException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.shery.digiledger.exception.occupancy.OccupancyAlreadyExistsException;
import com.shery.digiledger.exception.occupancy.OccupancyNotFoundException;
import com.shery.digiledger.exception.room.RoomAlreadyExistsException;

import io.jsonwebtoken.JwtException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex) {

        ErrorResponse err = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("Route Not Found")
                .message(ex.getMessage())
                .build();

        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    /**
     * Catches requests where the route exists, but the HTTP method used is not
     * supported
     * (e.g., trying to POST to a @GetMapping route).
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex) {

        ErrorResponse err = ErrorResponse.builder()
                .status(HttpStatus.METHOD_NOT_ALLOWED.value())
                .error("Method Not Allowed")
                .message(ex.getMessage())
                .build();

        return new ResponseEntity<>(err, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<?> handleRoomNotFoundException(RoomNotFoundException exception) {
        ErrorResponse productNotFound = new ErrorResponse(
                exception.getMessage(),
                "Room not found",
                HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(productNotFound, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(RoomAlreadyExistsException.class)
    public ResponseEntity<?> handleRoomAlreadyExitsException(RoomAlreadyExistsException exception) {
        ErrorResponse userAlreadyExists = new ErrorResponse(
                exception.getMessage(),
                "Room already exists",
                HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(userAlreadyExists, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(OccupancyNotFoundException.class)
    public ResponseEntity<?> handleOccupancyNotFoundException(OccupancyNotFoundException exception) {
        ErrorResponse productNotFound = new ErrorResponse(
                exception.getMessage(),
                "Occupancy not found",
                HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(productNotFound, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(OccupancyAlreadyExistsException.class)
    public ResponseEntity<?> handleOccupancyAlreadyExistsException(OccupancyAlreadyExistsException exception) {
        ErrorResponse productNotFound = new ErrorResponse(
                exception.getMessage(),
                "Occupancy already exists",
                HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(productNotFound, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFoundException(UserNotFoundException exception) {
        ErrorResponse userNotFound = new ErrorResponse(
                exception.getMessage(),
                "User Not Found",
                HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(userNotFound, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleUserNotFoundException(HttpMessageNotReadableException exception) {
        ErrorResponse userNotFound = new ErrorResponse(
                exception.getMessage(),
                "Invalid Request Body",
                HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(userNotFound, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {

        // 1. Get the list of field errors
        FieldError fieldError = ex.getBindingResult().getFieldError();

        // 2. Extract the relevant message
        String validationMessage = "Request Body Validation failed";

        if (fieldError != null) {
            // This is the key step: it gets the default message like "electricityStatus
            // must be PAID or UNPAID"
            validationMessage = fieldError.getDefaultMessage();
        }

        // 3. Prepare the desired custom response
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErrorResponse response = new ErrorResponse(
                validationMessage, // The clean message
                "Request Body Validation failed", // The "error" value
                status // The status code
        );
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleUserAlreadyExitsException(IllegalArgumentException exception) {
        ErrorResponse response = new ErrorResponse(
                exception.getMessage(),
                "Invalid Argument",
                HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentialsException(BadCredentialsException exception) {
        ErrorResponse userAlreadyExists = new ErrorResponse(
                exception.getMessage(),
                "Invalid username or password",
                HttpStatus.UNAUTHORIZED);
        return new ResponseEntity<>(userAlreadyExists, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDeniedException(AccessDeniedException e) {
        ErrorResponse accessDeniedException = new ErrorResponse(
                e.getMessage(),
                "Access denied: Insufficient permissions",
                HttpStatus.UNAUTHORIZED);
        return new ResponseEntity<>(accessDeniedException, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<?> handleJwtException(JwtException e) {
        ErrorResponse jwtException = new ErrorResponse(
                e.getMessage(),
                "Invalid JWT Token",
                HttpStatus.UNAUTHORIZED);
        return new ResponseEntity<>(jwtException, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<?> handleException(InsufficientAuthenticationException e) {
        ErrorResponse exception = new ErrorResponse(
                e.getMessage(),
                "Unauthorized token or Insufficient Authentication",
                HttpStatus.UNAUTHORIZED);

        return new ResponseEntity<>(exception, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleGenericRuntimeException(RuntimeException exception) {
        ErrorResponse errorDetails = new ErrorResponse(
                exception.getMessage(),
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class) // <--- CHANGE RuntimeException.class to Exception.class
    public ResponseEntity<?> handleGenericFallbackException(Exception exception) {
        // Log the severe error details for debugging
        System.err.println("--- FATAL FALLBACK ERROR ---");
        exception.getStackTrace();

        ErrorResponse errorDetails = new ErrorResponse(
                "An unexpected error occurred. Please try again or contact support.",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR);

        // Use the generic exception's message only for logging, not exposing to the
        // client
        // errorDetails.setDetailedMessage(exception.getMessage());

        return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    // @ExceptionHandler(Exception.class)
    // public ResponseEntity<?> handleException(Exception e){
    //// System.out.println("Console by dev:" + e.getMessage());
    //
    // ErrorResponse exception = new ErrorResponse(
    // e.getMessage(),
    // "Unexpected error occurred",
    // HttpStatus.INTERNAL_SERVER_ERROR
    // );
    // return new ResponseEntity<>(exception, HttpStatus.INTERNAL_SERVER_ERROR);
    // }

    // @ResponseStatus(HttpStatus.BAD_REQUEST)
    // @ExceptionHandler(MethodArgumentNotValidException.class)
    // public Map<String, String>
    // handleValidationExceptions(MethodArgumentNotValidException ex) {
    // Map<String, String> errors = new HashMap<>();
    // ex.getBindingResult().getAllErrors().forEach((error) -> {
    // String fieldName = ((FieldError) error).getField();
    // String errorMessage = error.getDefaultMessage();
    // errors.put(fieldName, errorMessage);
    // });
    // return errors;
    // }
}