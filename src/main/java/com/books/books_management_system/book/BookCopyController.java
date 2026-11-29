package com.books.books_management_system.book;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookCopyController {

	private final BookCopyService copyService;

	public BookCopyController(BookCopyService copyService) {
		this.copyService = copyService;
	}

	@PostMapping("/api/books/{bookId}/copies")
	public ResponseEntity<BookCopyResponse> create(@PathVariable Long bookId,
			@Valid @RequestBody BookCopyRequest request) {
		BookCopyResponse copy = copyService.create(bookId, request);
		return ResponseEntity.created(URI.create("/api/copies/" + copy.id())).body(copy);
	}

	@GetMapping("/api/books/{bookId}/copies")
	public List<BookCopyResponse> listByBook(@PathVariable Long bookId) {
		return copyService.listByBook(bookId);
	}

	@GetMapping("/api/copies/{id}")
	public BookCopyResponse get(@PathVariable Long id) {
		return copyService.get(id);
	}

	@GetMapping(value = "/api/copies", params = "barcode")
	public BookCopyResponse getByBarcode(@RequestParam String barcode) {
		return copyService.getByBarcode(barcode);
	}

	@PutMapping("/api/copies/{id}")
	public BookCopyResponse update(@PathVariable Long id,
			@Valid @RequestBody UpdateBookCopyRequest request) {
		return copyService.update(id, request);
	}

	@DeleteMapping("/api/copies/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		copyService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
