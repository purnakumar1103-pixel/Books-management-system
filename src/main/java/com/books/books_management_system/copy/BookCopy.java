package com.books.books_management_system.copy;

import com.books.books_management_system.book.Book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "book_copies")
public class BookCopy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;

	@Column(nullable = false, unique = true, length = 64)
	private String barcode;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private CopyStatus status;

	protected BookCopy() {
	}

	public BookCopy(Book book, String barcode, CopyStatus status) {
		this.book = book;
		this.barcode = barcode;
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public Book getBook() {
		return book;
	}

	public String getBarcode() {
		return barcode;
	}

	public CopyStatus getStatus() {
		return status;
	}

	public void update(String barcode, CopyStatus status) {
		this.barcode = barcode;
		this.status = status;
	}
}
