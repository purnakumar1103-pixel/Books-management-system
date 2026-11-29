package com.books.books_management_system.copy;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CopyRequest(
		@NotBlank @Size(max = 64) String barcode,
		CopyStatus status) {
}
