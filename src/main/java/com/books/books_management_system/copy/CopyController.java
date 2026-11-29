package com.books.books_management_system.copy;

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
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CopyController {

	private final CopyService service;

	public CopyController(CopyService service) {
		this.service = service;
	}

	@PostMapping("/api/books/{bookId}/copies")
	public ResponseEntity<CopyResponse> create(@PathVariable Long bookId,
			@Valid @RequestBody CopyRequest request) {
		CopyResponse copy = service.create(bookId, request);
		return ResponseEntity.created(URI.create("/api/books/" + bookId + "/copies/" + copy.id()))
				.body(copy);
	}

	@GetMapping("/api/books/{bookId}/copies")
	public List<CopyResponse> list(@PathVariable Long bookId) {
		return service.list(bookId);
	}

	@GetMapping("/api/books/{bookId}/copies/{copyId}")
	public CopyResponse get(@PathVariable Long bookId, @PathVariable Long copyId) {
		return service.get(bookId, copyId);
	}

	@PutMapping("/api/books/{bookId}/copies/{copyId}")
	public CopyResponse update(@PathVariable Long bookId, @PathVariable Long copyId,
			@Valid @RequestBody CopyRequest request) {
		return service.update(bookId, copyId, request);
	}

	@DeleteMapping("/api/books/{bookId}/copies/{copyId}")
	public ResponseEntity<Void> delete(@PathVariable Long bookId, @PathVariable Long copyId) {
		service.delete(bookId, copyId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/api/copies/{copyId}")
	public CopyResponse get(@PathVariable Long copyId) {
		return service.get(copyId);
	}

	@PutMapping("/api/copies/{copyId}")
	public CopyResponse update(@PathVariable Long copyId, @Valid @RequestBody CopyRequest request) {
		return service.update(copyId, request);
	}

	@DeleteMapping("/api/copies/{copyId}")
	public ResponseEntity<Void> delete(@PathVariable Long copyId) {
		service.delete(copyId);
		return ResponseEntity.noContent().build();
	}
}
