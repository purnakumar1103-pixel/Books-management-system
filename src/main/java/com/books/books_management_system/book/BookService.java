package com.books.books_management_system.book;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

	private static final Set<String> SORT_FIELDS = Set.of(
			"id", "title", "author", "isbn", "publisher", "publicationYear", "genre");

	private final BookRepository repository;
	private final BookCopyRepository copyRepository;

	public BookService(BookRepository repository, BookCopyRepository copyRepository) {
		this.repository = repository;
		this.copyRepository = copyRepository;
	}

	@Transactional
	public BookResponse create(BookRequest request) {
		Book book = new Book(request.title().trim(), request.author().trim(), request.normalizedIsbn(),
				optionalText(request.description()), optionalText(request.publisher()),
				request.publicationYear(), optionalText(request.genre()));
		return BookResponse.from(repository.save(book), 0L, 0L);
	}

	@Transactional(readOnly = true)
	public BookResponse get(Long id) {
		Book book = findBook(id);
		long total = copyRepository.countByBookId(id);
		long available = copyRepository.countByBookIdAndStatus(id, CopyStatus.AVAILABLE);
		return BookResponse.from(book, total, available);
	}

	@Transactional(readOnly = true)
	public Page<BookResponse> list(String query, Pageable pageable) {
		if (pageable.getPageSize() > 100) {
			throw new InvalidBookQueryException("Page size must be at most 100");
		}
		pageable.getSort().forEach(order -> {
			if (!SORT_FIELDS.contains(order.getProperty())) {
				throw new InvalidBookQueryException("Unsupported sort field: " + order.getProperty());
			}
		});
		String search = query == null ? null : query.trim();
		String isbnSearch = search == null ? null : search.replaceAll("[\\s-]", "");
		if (isbnSearch != null && isbnSearch.isEmpty()) {
			isbnSearch = search;
		}
		Page<Book> books = search == null || search.isBlank()
				? repository.findAll(pageable)
				: repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(
						search, search, isbnSearch, pageable);

		List<Long> bookIds = books.getContent().stream().map(Book::getId).toList();
		Map<Long, BookCopyRepository.BookCopySummary> summaryMap = bookIds.isEmpty()
				? Map.of()
				: copyRepository.countCopiesByBookIds(bookIds).stream()
						.collect(Collectors.toMap(
								BookCopyRepository.BookCopySummary::getBookId,
								s -> s,
								(s1, s2) -> s1));

		return books.map(book -> {
			BookCopyRepository.BookCopySummary summary = summaryMap.get(book.getId());
			long total = summary == null ? 0L : summary.getTotalCopies();
			long available = summary == null ? 0L : summary.getAvailableCopies();
			return BookResponse.from(book, total, available);
		});
	}

	@Transactional
	public BookResponse update(Long id, BookRequest request) {
		Book book = findBook(id);
		book.update(request.title().trim(), request.author().trim(), request.normalizedIsbn(),
				optionalText(request.description()), optionalText(request.publisher()),
				request.publicationYear(), optionalText(request.genre()));
		long total = copyRepository.countByBookId(id);
		long available = copyRepository.countByBookIdAndStatus(id, CopyStatus.AVAILABLE);
		return BookResponse.from(book, total, available);
	}

	@Transactional
	public void delete(Long id) {
		Book book = findBook(id);
		copyRepository.deleteByBookId(id);
		repository.delete(book);
	}

	private Book findBook(Long id) {
		return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
	}

	private static String optionalText(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
