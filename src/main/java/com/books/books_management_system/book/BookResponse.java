package com.books.books_management_system.book;

public record BookResponse(
		Long id,
		String title,
		String author,
		String isbn,
		String description,
		String publisher,
		Integer publicationYear,
		String genre,
		long totalCopies,
		long availableCopies) {

	public static BookResponse from(Book book) {
		return from(book, 0L, 0L);
	}

	public static BookResponse from(Book book, long totalCopies, long availableCopies) {
		return new BookResponse(
				book.getId(),
				book.getTitle(),
				book.getAuthor(),
				book.getIsbn(),
				book.getDescription(),
				book.getPublisher(),
				book.getPublicationYear(),
				book.getGenre(),
				totalCopies,
				availableCopies);
	}
}
