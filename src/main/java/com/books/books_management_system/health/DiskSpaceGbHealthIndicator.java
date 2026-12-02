package com.books.books_management_system.health;

import java.io.File;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DiskSpaceGbHealthIndicator implements HealthIndicator {

	private static final long THRESHOLD_BYTES = 10 * 1024 * 1024;
	private static final double BYTES_PER_GB = 1_000_000_000.0;

	@Override
	public Health health() {
		File path = new File(".").getAbsoluteFile();
		long totalBytes = path.getTotalSpace();
		long freeBytes = path.getFreeSpace();

		Health.Builder result = freeBytes >= THRESHOLD_BYTES ? Health.up() : Health.down();
		return result
				.withDetail("totalGB", roundToTwoDecimals(totalBytes / BYTES_PER_GB))
				.withDetail("freeGB", roundToTwoDecimals(freeBytes / BYTES_PER_GB))
				.withDetail("thresholdGB", roundToTwoDecimals(THRESHOLD_BYTES / BYTES_PER_GB))
				.withDetail("path", path.getPath())
				.withDetail("exists", path.exists())
				.build();
	}

	private double roundToTwoDecimals(double value) {
		return Math.round(value * 100.0) / 100.0;
	}
}
