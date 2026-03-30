package ch.etml.es.payroll.Controllers;

import ch.etml.es.payroll.Entities.Department;
import ch.etml.es.payroll.Entities.Employee;
import ch.etml.es.payroll.PayrollApplication;
import ch.etml.es.payroll.Repositories.DepartmentRepository;
import ch.etml.es.payroll.Repositories.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = PayrollApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class DepartmentPutTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setup() {
        departmentRepository.deleteAll();
        employeeRepository.deleteAll();
    }

    @Test
    void when_updating_department_employees_then_employees_are_assigned() {
        // GIVEN
        Department department = departmentRepository.save(new Department("IT"));
        Employee emp1 = employeeRepository.save(new Employee("Alice", "Dev"));
        Employee emp2 = employeeRepository.save(new Employee("Bob", "Ops"));

        Map<String, List<Long>> requestBody = new HashMap<>();
        requestBody.put("employees", Arrays.asList(emp1.getId(), emp2.getId()));

        HttpEntity<Map<String, List<Long>>> request = new HttpEntity<>(requestBody);

        // WHEN
        ResponseEntity<Department> response = restTemplate.exchange(
                "/api/v1/departments/" + department.getId(),
                HttpMethod.PUT,
                request,
                Department.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Department updatedDepartment = response.getBody();
        assertThat(updatedDepartment).isNotNull();
        assertThat(updatedDepartment.getEmployees()).hasSize(2);
        assertThat(updatedDepartment.getEmployees()).extracting(Employee::getName)
                .containsExactlyInAnyOrder("Alice", "Bob");
    }

    @Test
    void when_updating_department_employees_idempotency() {
        // GIVEN
        Department department = departmentRepository.save(new Department("HR"));
        Employee emp1 = employeeRepository.save(new Employee("Charlie", "Recruiter"));

        Map<String, List<Long>> requestBody = new HashMap<>();
        requestBody.put("employees", Arrays.asList(emp1.getId()));

        HttpEntity<Map<String, List<Long>>> request = new HttpEntity<>(requestBody);

        // WHEN - First Call
        restTemplate.exchange(
                "/api/v1/departments/" + department.getId(),
                HttpMethod.PUT,
                request,
                Department.class
        );

        // WHEN - Second Call (same data)
        ResponseEntity<Department> response = restTemplate.exchange(
                "/api/v1/departments/" + department.getId(),
                HttpMethod.PUT,
                request,
                Department.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Department updatedDepartment = response.getBody();
        assertThat(updatedDepartment).isNotNull();
        assertThat(updatedDepartment.getEmployees()).hasSize(1);
        assertThat(updatedDepartment.getEmployees().get(0).getName()).isEqualTo("Charlie");
    }

    @Test
    void when_updating_non_existing_department_then_not_found() {
        // GIVEN
        Map<String, List<Long>> requestBody = new HashMap<>();
        requestBody.put("employees", Collections.emptyList());

        HttpEntity<Map<String, List<Long>>> request = new HttpEntity<>(requestBody);

        // WHEN
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/departments/999",
                HttpMethod.PUT,
                request,
                String.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("Could not find department 999");
    }
}
