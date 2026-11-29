package com.books.books_management_system.book;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateBookCopyRequest(
		@Size(max = 64) String barcode,
		@NotNull CopyStatus status,
		@Size(max = 500) String notes) {
}
