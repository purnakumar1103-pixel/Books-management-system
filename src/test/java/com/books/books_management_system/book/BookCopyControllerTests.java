package com.books.books_management_system.book;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class BookCopyControllerTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private BookCopyRepository copyRepository;

	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		copyRepository.deleteAll();
		bookRepository.deleteAll();
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void createsReadsUpdatesAndDeletesCopy() throws Exception {
		Book book = bookRepository.save(new Book("Design Patterns", "GoF", "9780201633610"));

		String location = mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"DP-001","status":"AVAILABLE","notes":"Brand new"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.barcode").value("DP-001"))
				.andExpect(jsonPath("$.status").value("AVAILABLE"))
				.andExpect(jsonPath("$.notes").value("Brand new"))
				.andExpect(jsonPath("$.bookId").value(book.getId()))
				.andReturn().getResponse().getHeader("Location");

		mvc.perform(get(location))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.barcode").value("DP-001"))
				.andExpect(jsonPath("$.status").value("AVAILABLE"));

		mvc.perform(get("/api/copies").param("barcode", "DP-001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.barcode").value("DP-001"));

		mvc.perform(put(location)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"MAINTENANCE","notes":"Spine damaged"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MAINTENANCE"))
				.andExpect(jsonPath("$.notes").value("Spine damaged"));

		mvc.perform(delete(location)).andExpect(status().isNoContent());

		mvc.perform(get(location))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").exists());
	}

	@Test
	void reflectsTotalAndAvailableCopyCountsInBookCatalog() throws Exception {
		Book book = bookRepository.save(new Book("Refactoring", "Martin Fowler", "9780201485677"));

		mvc.perform(get("/api/books/" + book.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCopies").value(0))
				.andExpect(jsonPath("$.availableCopies").value(0));

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"REF-001","status":"AVAILABLE"}
						"""))
				.andExpect(status().isCreated());

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"REF-002","status":"AVAILABLE"}
						"""))
				.andExpect(status().isCreated());

		mvc.perform(get("/api/books/" + book.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCopies").value(2))
				.andExpect(jsonPath("$.availableCopies").value(2));

		mvc.perform(get("/api/books/" + book.getId() + "/copies"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].barcode").value("REF-001"))
				.andExpect(jsonPath("$[1].barcode").value("REF-002"));

		BookCopy copy2 = copyRepository.findByBarcode("REF-002").orElseThrow();
		mvc.perform(put("/api/copies/" + copy2.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"LOANED"}
						"""))
				.andExpect(status().isOk());

		mvc.perform(get("/api/books/" + book.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalCopies").value(2))
				.andExpect(jsonPath("$.availableCopies").value(1));

		mvc.perform(get("/api/books").param("q", "Refactoring"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].totalCopies").value(2))
				.andExpect(jsonPath("$.content[0].availableCopies").value(1));
	}

	@Test
	void rejectsDuplicateBarcodesAndInvalidInputs() throws Exception {
		Book book = bookRepository.save(new Book("Clean Architecture", "Robert Martin", "9780134494166"));

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"CA-001"}
						"""))
				.andExpect(status().isCreated());

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"CA-001"}
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("A book copy with barcode 'CA-001' already exists"));

		mvc.perform(post("/api/books/" + book.getId() + "/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":" "}
						"""))
				.andExpect(status().isBadRequest());

		mvc.perform(post("/api/books/99999/copies")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barcode":"UNKNOWN-001"}
						"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Book 99999 was not found"));

		mvc.perform(get("/api/copies/99999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Book copy 99999 was not found"));
	}

	@Test
	void rejectsDeletingLoanedCopy() throws Exception {
		Book book = bookRepository.save(new Book("Domain-Driven Design", "Eric Evans", "9780321125217"));
		BookCopy copy = copyRepository.save(new BookCopy(book, "DDD-001", CopyStatus.LOANED, null));

		mvc.perform(delete("/api/copies/" + copy.getId()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Cannot delete a copy that is currently on loan"));
	}
}
