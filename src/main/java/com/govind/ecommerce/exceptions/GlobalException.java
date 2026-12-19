package com.govind.ecommerce.exceptions;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalException {
    @ExceptionHandler(SellerException.class)
    public ResponseEntity<ErrorDetails> sellerExceptionHandler(SellerException se, WebRequest req)
    {
        ErrorDetails errorDetails = new ErrorDetails();
        errorDetails.setError(se.getMessage());
        errorDetails.setDetails(req.getDescription(false));
        errorDetails.setTimestamp(LocalDateTime.now());
        return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);

    }

@ExceptionHandler(ProductException.class)
public ResponseEntity<ErrorDetails> ProductExceptionHandler(ProductException se, WebRequest req)
{
    ErrorDetails errorDetails = new ErrorDetails();
    errorDetails.setError(se.getMessage());
    errorDetails.setDetails(req.getDescription(false));
    errorDetails.setTimestamp(LocalDateTime.now());
    return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
}

@ExceptionHandler(MethodArgumentTypeMismatchException.class)
public ResponseEntity<ErrorDetails> MethodArgumentMismatch(MethodArgumentTypeMismatchException se, WebRequest req)
{
    ErrorDetails errorDetails = new ErrorDetails();
        errorDetails.setError("Invalid value "+se.getValue()+" for parameter "+se.getName());
    errorDetails.setDetails(req.getDescription(false));
    errorDetails.setTimestamp(LocalDateTime.now());
    return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
}

}
