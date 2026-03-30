package ch.etml.es.payroll.Services;

import ch.etml.es.payroll.Controllers.DepartmentNotFoundException;
import ch.etml.es.payroll.Entities.Department;
import ch.etml.es.payroll.Entities.Employee;
import ch.etml.es.payroll.Repositories.DepartmentRepository;
import ch.etml.es.payroll.Repositories.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public Department updateDepartmentEmployees(Long departmentId, List<Long> employeeIds) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(departmentId));

        List<Employee> employees = employeeRepository.findAllById(employeeIds);
        department.setEmployees(employees);

        return departmentRepository.save(department);
    }
}
