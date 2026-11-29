package com.books.books_management_system.copy;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CopyExceptionHandler {

	@ExceptionHandler(CopyNotFoundException.class)
	public ProblemDetail handleNotFound(CopyNotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(DuplicateBarcodeException.class)
	public ProblemDetail handleDuplicate(DuplicateBarcodeException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
	}
}
