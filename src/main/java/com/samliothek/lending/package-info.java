/**
 * Lending module: loans, borrowing rules, and borrowing history.
 * Talks to catalog/member only through their named {@code api} interfaces.
 */
@org.springframework.modulith.ApplicationModule(
    allowedDependencies = { "shared", "catalog :: api", "member :: api" }
)
package com.samliothek.lending;
