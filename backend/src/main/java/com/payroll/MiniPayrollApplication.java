package com.payroll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MiniPayrollApplication {

    public static void main(String[] args) {
        normalizeDatabaseUrl();
        SpringApplication.run(MiniPayrollApplication.class, args);
    }

    /**
     * Render Postgres connection strings look like postgres://user:pass@host/db.
     * JDBC needs jdbc:postgresql://...
     */
    private static void normalizeDatabaseUrl() {
        convertEnvToJdbc("SPRING_DATASOURCE_URL");
        convertEnvToJdbc("DATABASE_URL");
    }

    private static void convertEnvToJdbc(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return;
        }
        String normalized = value.trim();
        if (normalized.startsWith("postgres://")) {
            normalized = "jdbc:postgresql://" + normalized.substring("postgres://".length());
        } else if (normalized.startsWith("postgresql://")) {
            normalized = "jdbc:postgresql://" + normalized.substring("postgresql://".length());
        }
        if (!normalized.equals(value)) {
            System.setProperty("spring.datasource.url", normalized);
        }
    }
}
