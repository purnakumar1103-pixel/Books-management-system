package com.books.books_management_system.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookCopyRequest(
		@NotBlank @Size(max = 64) String barcode,
		CopyStatus status,
		@Size(max = 500) String notes) {
}
