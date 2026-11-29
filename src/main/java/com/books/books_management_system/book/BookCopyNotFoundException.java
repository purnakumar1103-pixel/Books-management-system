package com.books.books_management_system.book;

public class BookCopyNotFoundException extends RuntimeException {

	public BookCopyNotFoundException(Long id) {
		super("Book copy " + id + " was not found");
	}

	public BookCopyNotFoundException(String barcode) {
		super("Book copy with barcode '" + barcode + "' was not found");
	}
}
