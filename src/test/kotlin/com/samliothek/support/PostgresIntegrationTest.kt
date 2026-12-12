package com.samliothek.support

import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * Shared Postgres Testcontainers wiring. Prefer this over copy-pasting containers per class.
 *
 * The database is a JVM singleton (not `@Container` per class) so Spring contexts
 * don't keep a stale mapped port after Testcontainers recycles the container.
 */
@IntegrationTest
abstract class PostgresIntegrationTest {
    companion object {
        val postgres: PostgreSQLContainer =
            PostgreSQLContainer("postgres:17")
                .withDatabaseName("samliothek")
                .withUsername("samliothek")
                .withPassword("samliothek")
                .also { container ->
                    if (!container.isRunning) {
                        container.start()
                    }
                }

        @DynamicPropertySource
        @JvmStatic
        fun registerDatasource(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
            registry.add("spring.docker.compose.enabled") { "false" }
        }
    }
}
