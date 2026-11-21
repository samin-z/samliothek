package com.samliothek.support

import org.junit.jupiter.api.Tag
import java.lang.annotation.Inherited

/**
 * Marks tests that need Docker/Testcontainers.
 * Excluded from `ciLocal` / pre-commit; still run in `./gradlew check` and CI.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@Inherited
@Tag("integration")
annotation class IntegrationTest
