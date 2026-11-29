package com.books.books_management_system.copy;

public record CopyResponse(Long id, Long bookId, String barcode, CopyStatus status) {

	public static CopyResponse from(BookCopy copy) {
		return new CopyResponse(copy.getId(), copy.getBook().getId(), copy.getBarcode(), copy.getStatus());
	}
}
