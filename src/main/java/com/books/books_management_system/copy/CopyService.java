package com.books.books_management_system.copy;

import java.util.List;

import com.books.books_management_system.book.Book;
import com.books.books_management_system.book.BookNotFoundException;
import com.books.books_management_system.book.BookRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CopyService {

	private final CopyRepository copyRepository;
	private final BookRepository bookRepository;

	public CopyService(CopyRepository copyRepository, BookRepository bookRepository) {
		this.copyRepository = copyRepository;
		this.bookRepository = bookRepository;
	}

	@Transactional
	public CopyResponse create(Long bookId, CopyRequest request) {
		Book book = findBook(bookId);
		String barcode = request.barcode().trim();
		if (copyRepository.existsByBarcode(barcode)) {
			throw new DuplicateBarcodeException(barcode);
		}
		CopyStatus status = request.status() == null ? CopyStatus.AVAILABLE : request.status();
		return CopyResponse.from(copyRepository.save(new BookCopy(book, barcode, status)));
	}

	@Transactional(readOnly = true)
	public List<CopyResponse> list(Long bookId) {
		findBook(bookId);
		return copyRepository.findByBookIdOrderByIdAsc(bookId).stream()
				.map(CopyResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public CopyResponse get(Long bookId, Long copyId) {
		return CopyResponse.from(findCopyForBook(bookId, copyId));
	}

	@Transactional(readOnly = true)
	public CopyResponse get(Long copyId) {
		return CopyResponse.from(copyRepository.findById(copyId)
				.orElseThrow(() -> new CopyNotFoundException(copyId)));
	}

	@Transactional
	public CopyResponse update(Long bookId, Long copyId, CopyRequest request) {
		BookCopy copy = findCopyForBook(bookId, copyId);
		return update(copy, request);
	}

	@Transactional
	public CopyResponse update(Long copyId, CopyRequest request) {
		BookCopy copy = copyRepository.findById(copyId)
				.orElseThrow(() -> new CopyNotFoundException(copyId));
		return update(copy, request);
	}

	private CopyResponse update(BookCopy copy, CopyRequest request) {
		String barcode = request.barcode().trim();
		if (copyRepository.existsByBarcodeAndIdNot(barcode, copy.getId())) {
			throw new DuplicateBarcodeException(barcode);
		}
		CopyStatus status = request.status() == null ? copy.getStatus() : request.status();
		copy.update(barcode, status);
		return CopyResponse.from(copy);
	}

	@Transactional
	public void delete(Long bookId, Long copyId) {
		copyRepository.delete(findCopyForBook(bookId, copyId));
	}

	@Transactional
	public void delete(Long copyId) {
		copyRepository.delete(copyRepository.findById(copyId)
				.orElseThrow(() -> new CopyNotFoundException(copyId)));
	}

	private Book findBook(Long bookId) {
		return bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
	}

	private BookCopy findCopyForBook(Long bookId, Long copyId) {
		findBook(bookId);
		BookCopy copy = copyRepository.findById(copyId)
				.orElseThrow(() -> new CopyNotFoundException(copyId));
		if (!copy.getBook().getId().equals(bookId)) {
			throw new CopyNotFoundException(copyId);
		}
		return copy;
	}
}
