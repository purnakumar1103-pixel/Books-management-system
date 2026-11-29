package com.books.books_management_system.book;

public record BookResponse(Long id, String title, String author, String isbn,
		long totalCopies, long availableCopies) {

	public static BookResponse from(Book book) {
		return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), 0, 0);
	}

	public static BookResponse from(Book book, long totalCopies, long availableCopies) {
		return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(),
				totalCopies, availableCopies);
	}
}
