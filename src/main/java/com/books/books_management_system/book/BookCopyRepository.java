package com.books.books_management_system.book;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

	List<BookCopy> findByBookIdOrderByIdAsc(Long bookId);

	Optional<BookCopy> findByBarcode(String barcode);

	boolean existsByBarcode(String barcode);

	long countByBookId(Long bookId);

	long countByBookIdAndStatus(Long bookId, CopyStatus status);

	void deleteByBookId(Long bookId);

	@Query("SELECT c.book.id AS bookId, COUNT(c) AS totalCopies, " +
			"SUM(CASE WHEN c.status = com.books.books_management_system.book.CopyStatus.AVAILABLE THEN 1L ELSE 0L END) AS availableCopies " +
			"FROM BookCopy c WHERE c.book.id IN :bookIds GROUP BY c.book.id")
	List<BookCopySummary> countCopiesByBookIds(@Param("bookIds") Collection<Long> bookIds);

	interface BookCopySummary {
		Long getBookId();
		long getTotalCopies();
		long getAvailableCopies();
	}
}
