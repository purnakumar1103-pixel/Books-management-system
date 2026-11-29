package com.books.books_management_system.book;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookCopyService {

	private final BookRepository bookRepository;
	private final BookCopyRepository copyRepository;

	public BookCopyService(BookRepository bookRepository, BookCopyRepository copyRepository) {
		this.bookRepository = bookRepository;
		this.copyRepository = copyRepository;
	}

	@Transactional
	public BookCopyResponse create(Long bookId, BookCopyRequest request) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new BookNotFoundException(bookId));

		String barcode = request.barcode().trim();
		if (copyRepository.existsByBarcode(barcode)) {
			throw new DuplicateBarcodeException(barcode);
		}

		BookCopy copy = new BookCopy(book, barcode, request.status(), optionalText(request.notes()));
		return BookCopyResponse.from(copyRepository.save(copy));
	}

	@Transactional(readOnly = true)
	public List<BookCopyResponse> listByBook(Long bookId) {
		if (!bookRepository.existsById(bookId)) {
			throw new BookNotFoundException(bookId);
		}
		return copyRepository.findByBookIdOrderByIdAsc(bookId)
				.stream()
				.map(BookCopyResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public BookCopyResponse get(Long id) {
		return BookCopyResponse.from(findCopy(id));
	}

	@Transactional(readOnly = true)
	public BookCopyResponse getByBarcode(String barcode) {
		String trimmedBarcode = barcode == null ? "" : barcode.trim();
		BookCopy copy = copyRepository.findByBarcode(trimmedBarcode)
				.orElseThrow(() -> new BookCopyNotFoundException(trimmedBarcode));
		return BookCopyResponse.from(copy);
	}

	@Transactional
	public BookCopyResponse update(Long id, UpdateBookCopyRequest request) {
		BookCopy copy = findCopy(id);

		String newBarcode = request.barcode() == null || request.barcode().isBlank()
				? null
				: request.barcode().trim();

		if (newBarcode != null && !newBarcode.equalsIgnoreCase(copy.getBarcode())) {
			if (copyRepository.existsByBarcode(newBarcode)) {
				throw new DuplicateBarcodeException(newBarcode);
			}
		}

		copy.update(newBarcode, request.status(), optionalText(request.notes()));
		return BookCopyResponse.from(copy);
	}

	@Transactional
	public void delete(Long id) {
		BookCopy copy = findCopy(id);
		if (copy.getStatus() == CopyStatus.LOANED) {
			throw new IllegalStateException("Cannot delete a copy that is currently on loan");
		}
		copyRepository.delete(copy);
	}

	private BookCopy findCopy(Long id) {
		return copyRepository.findById(id)
				.orElseThrow(() -> new BookCopyNotFoundException(id));
	}

	private static String optionalText(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
