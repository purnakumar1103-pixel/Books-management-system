package com.books.books_management_system.copy;

public class CopyNotFoundException extends RuntimeException {

	public CopyNotFoundException(Long id) {
		super("Book copy " + id + " was not found");
	}
}
