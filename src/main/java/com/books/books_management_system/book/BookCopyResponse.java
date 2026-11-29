package com.books.books_management_system.book;

public record BookCopyResponse(
		Long id,
		Long bookId,
		String barcode,
		CopyStatus status,
		String notes) {

	public static BookCopyResponse from(BookCopy copy) {
		return new BookCopyResponse(
				copy.getId(),
				copy.getBook().getId(),
				copy.getBarcode(),
				copy.getStatus(),
				copy.getNotes());
	}
}
