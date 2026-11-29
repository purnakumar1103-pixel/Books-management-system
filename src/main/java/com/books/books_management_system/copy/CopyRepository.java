package com.books.books_management_system.copy;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CopyRepository extends JpaRepository<BookCopy, Long> {

	List<BookCopy> findByBookIdOrderByIdAsc(Long bookId);

	long countByBookId(Long bookId);

	long countByBookIdAndStatus(Long bookId, CopyStatus status);

	boolean existsByBarcode(String barcode);

	boolean existsByBarcodeAndIdNot(String barcode, Long id);
}
