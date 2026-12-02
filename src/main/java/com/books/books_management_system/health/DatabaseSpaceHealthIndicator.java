package com.books.books_management_system.health;

import java.util.Map;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSpaceHealthIndicator implements HealthIndicator {

	private static final double BYTES_PER_GB = 1_000_000_000.0;

	private final JdbcTemplate jdbcTemplate;

	public DatabaseSpaceHealthIndicator(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public Health health() {
		try {
			Map<String, Object> databaseInfo = jdbcTemplate.queryForMap(
					"SELECT current_database() AS database_name, "
							+ "pg_database_size(current_database()) AS size_bytes");
			long sizeBytes = ((Number) databaseInfo.get("size_bytes")).longValue();
			return Health.up()
					.withDetail("database", databaseInfo.get("database_name"))
					.withDetail("sizeGB", roundToTwoDecimals(sizeBytes / BYTES_PER_GB))
					.build();
		}
		catch (DataAccessException exception) {
			return Health.down(exception).build();
		}
	}

	private double roundToTwoDecimals(double value) {
		return Math.round(value * 100.0) / 100.0;
	}
}
