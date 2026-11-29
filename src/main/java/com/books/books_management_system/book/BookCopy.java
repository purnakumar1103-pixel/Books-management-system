package com.books.books_management_system.book;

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
	@Column(nullable = false, length = 32)
	private CopyStatus status;

	@Column(length = 500)
	private String notes;

	protected BookCopy() {
	}

	public BookCopy(Book book, String barcode) {
		this(book, barcode, CopyStatus.AVAILABLE, null);
	}

	public BookCopy(Book book, String barcode, CopyStatus status, String notes) {
		this.book = book;
		this.barcode = barcode;
		this.status = status == null ? CopyStatus.AVAILABLE : status;
		this.notes = notes;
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

	public String getNotes() {
		return notes;
	}

	public void update(String barcode, CopyStatus status, String notes) {
		if (barcode != null && !barcode.isBlank()) {
			this.barcode = barcode;
		}
		if (status != null) {
			this.status = status;
		}
		this.notes = notes;
	}
}
