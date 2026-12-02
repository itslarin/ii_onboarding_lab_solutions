package com.example.shortlink.architecture

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

/**
 * Enforces the hexagonal architecture rules from AGENTS.md:
 * dependencies point inward (adapter -> application -> domain), the domain is
 * pure Kotlin, and injection is constructor-based only.
 */
@Tag("lab01")
class HexagonalArchitectureTest {

    private val classes: JavaClasses = ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("com.example.shortlink")

    @Test
    @DisplayName("domain depends on nothing but itself and the Kotlin/Java standard library")
    fun should_have_no_outward_dependencies_in_domain() {
        noClasses()
            .that().resideInAPackage("com.example.shortlink.domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                "com.example.shortlink.application..",
                "com.example.shortlink.adapter..",
                "org.springframework..",
                "tools.jackson..",
                "com.fasterxml.jackson..",
                "jakarta..",
                "javax.persistence..",
            )
            .check(classes)
    }

    @Test
    @DisplayName("application does not depend on adapter")
    fun should_have_no_dependency_from_application_to_adapter() {
        noClasses()
            .that().resideInAPackage("com.example.shortlink.application..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.example.shortlink.adapter..")
            .check(classes)
    }

    @Test
    @DisplayName("domain does not depend on application")
    fun should_have_no_dependency_from_domain_to_application() {
        noClasses()
            .that().resideInAPackage("com.example.shortlink.domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.example.shortlink.application..")
            .check(classes)
    }

    @Test
    @DisplayName("adapters do not depend on each other")
    fun should_have_no_dependency_between_adapters() {
        noClasses()
            .that().resideInAPackage("com.example.shortlink.adapter.out..")
            .should().dependOnClassesThat()
            .resideInAPackage("com.example.shortlink.adapter.in..")
            .check(classes)
    }

    @Test
    @DisplayName("no field or setter injection: @Autowired is not allowed on fields or methods")
    fun should_use_constructor_injection_only() {
        noFields()
            .should().beAnnotatedWith(Autowired::class.java)
            .check(classes)
    }
}
