package ch.etml.es.payroll.Services;

import ch.etml.es.payroll.Controllers.EmployeeAlreadyExistsException;
import ch.etml.es.payroll.Entities.Employee;
import ch.etml.es.payroll.Repositories.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Employee createEmployee(Employee newEmployee) {
        Optional<Employee> existingEmployee = repository.findByName(newEmployee.getName());
        if (existingEmployee.isPresent()) {
            throw new EmployeeAlreadyExistsException(newEmployee.getName());
        }
        return repository.save(newEmployee);
    }
}
