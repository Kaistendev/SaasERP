package dev.kaisten.SaasErp.service.hr;

import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.domain.hr.Employee;
import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.repository.hr.DepartmentRepository;
import dev.kaisten.SaasErp.repository.hr.EmployeeRepository;
import dev.kaisten.SaasErp.repository.hr.PositionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for the HR module repositories.
 * Uses Testcontainers to spin up a real PostgreSQL instance,
 * ensuring the JPA mappings and soft-delete behaviour work end-to-end.
 */
@SpringBootTest
@Testcontainers
class HrIntegrationTest {

    @Container
    @SuppressWarnings("resource") // Managed by @Testcontainers JUnit 5 extension — closed automatically after all tests
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("saas_erp_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> "6379");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // ──────────────────────────────────────────────────────
    // Department
    // ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Should persist and retrieve a Department")
    void shouldPersistDepartment() {
        Department dept = Department.builder()
                .name("Engineering")
                .description("Software engineering department")
                .build();

        Department saved = departmentRepository.save(dept);

        assertThat(saved.getId()).isNotNull();
        assertThat(departmentRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("Should soft-delete a Department (not visible after delete)")
    void shouldSoftDeleteDepartment() {
        Department dept = departmentRepository.save(
                Department.builder().name("Finance").description("Finance dept").build());

        departmentRepository.delete(dept);

        // @SQLRestriction ensures soft-deleted records are excluded from standard queries
        assertThat(departmentRepository.findById(dept.getId())).isEmpty();
    }

    @Test
    @DisplayName("Should return a page of Departments")
    void shouldReturnPagedDepartments() {
        departmentRepository.save(Department.builder().name("Marketing").build());
        departmentRepository.save(Department.builder().name("Legal").build());

        Page<Department> page = departmentRepository.findAll(PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(2);
    }

    // ──────────────────────────────────────────────────────
    // Position
    // ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Should persist and retrieve a Position")
    void shouldPersistPosition() {
        Position pos = positionRepository.save(
                Position.builder()
                        .title("Software Engineer")
                        .baseSalary(new BigDecimal("5000.00"))
                        .build());

        assertThat(pos.getId()).isNotNull();
        assertThat(positionRepository.findById(pos.getId())).isPresent();
    }

    // ──────────────────────────────────────────────────────
    // Employee
    // ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Should persist an Employee linked to a Department and Position")
    void shouldPersistEmployee() {
        Department dept = departmentRepository.save(
                Department.builder().name("IT").build());
        Position pos = positionRepository.save(
                Position.builder().title("Dev").baseSalary(new BigDecimal("4000.00")).build());

        Employee emp = employeeRepository.save(
                Employee.builder()
                        .firstName("Alice")
                        .lastName("Smith")
                        .email("alice.smith@example.com")
                        .hireDate(LocalDate.of(2024, 6, 1))
                        .salary(new BigDecimal("4000.00"))
                        .active(true)
                        .department(dept)
                        .position(pos)
                        .build());

        assertThat(emp.getId()).isNotNull();
        Employee found = employeeRepository.findById(emp.getId()).orElseThrow();
        assertThat(found.getEmail()).isEqualTo("alice.smith@example.com");
        assertThat(found.getDepartment().getName()).isEqualTo("IT");
    }

    @Test
    @DisplayName("Should soft-delete an Employee (not visible after delete)")
    void shouldSoftDeleteEmployee() {
        Department dept = departmentRepository.save(
                Department.builder().name("Ops").build());
        Position pos = positionRepository.save(
                Position.builder().title("Analyst").baseSalary(new BigDecimal("3500.00")).build());

        Employee emp = employeeRepository.save(
                Employee.builder()
                        .firstName("Bob")
                        .lastName("Jones")
                        .email("bob.jones@example.com")
                        .hireDate(LocalDate.now())
                        .salary(new BigDecimal("3500.00"))
                        .active(true)
                        .department(dept)
                        .position(pos)
                        .build());

        employeeRepository.delete(emp);

        assertThat(employeeRepository.findById(emp.getId())).isEmpty();
    }
}
