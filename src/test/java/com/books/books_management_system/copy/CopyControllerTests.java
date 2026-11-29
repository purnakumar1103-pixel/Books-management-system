package com.books.books_management_system.copy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.books.books_management_system.book.Book;
import com.books.books_management_system.book.BookRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class CopyControllerTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private CopyRepository copyRepository;

	private MockMvc mvc;

	private Book book;

	@BeforeEach
	void setUp() {
		copyRepository.deleteAll();
		bookRepository.deleteAll();
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
		book = bookRepository.save(new Book("Clean Code", "Robert Martin", "9780132350884"));
	}

	@Test
	void createsReadsUpdatesAndDeletesCopy() throws Exception {
		String location = mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"  COPY-001  "}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.barcode").value("COPY-001"))
				.andExpect(jsonPath("$.status").value("AVAILABLE"))
				.andReturn().getResponse().getHeader("Location");

		mvc.perform(get(location))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bookId").value(book.getId()));

		mvc.perform(get("/api/books/" + book.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCopies").value(1))
				.andExpect(jsonPath("$.availableCopies").value(1));

		mvc.perform(put(location)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"COPY-001","status":"LOANED"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("LOANED"));

		mvc.perform(get("/api/books/" + book.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCopies").value(1))
				.andExpect(jsonPath("$.availableCopies").value(0));

		mvc.perform(delete(location)).andExpect(status().isNoContent());
		mvc.perform(get(location)).andExpect(status().isNotFound());
	}

	@Test
	void rejectsDuplicateBarcodesAndInvalidCopies() throws Exception {
		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"COPY-DUP"}
						"""))
				.andExpect(status().isCreated());

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"COPY-DUP"}
						"""))
				.andExpect(status().isConflict());

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":" "}
						"""))
				.andExpect(status().isBadRequest());

		mvc.perform(get("/api/books/999999/copies"))
				.andExpect(status().isNotFound());
	}

	@Test
	void listsCopiesForABook() throws Exception {
		copyRepository.save(new BookCopy(book, "COPY-A", CopyStatus.AVAILABLE));
		copyRepository.save(new BookCopy(book, "COPY-B", CopyStatus.UNAVAILABLE));

		mvc.perform(get("/api/books/" + book.getId() + "/copies"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].barcode").value("COPY-A"))
				.andExpect(jsonPath("$[1].barcode").value("COPY-B"));
	}
}
