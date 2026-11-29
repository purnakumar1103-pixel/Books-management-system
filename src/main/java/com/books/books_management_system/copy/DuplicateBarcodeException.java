package com.books.books_management_system.copy;

public class DuplicateBarcodeException extends RuntimeException {

	public DuplicateBarcodeException(String barcode) {
		super("A book copy with barcode " + barcode + " already exists");
	}
}
