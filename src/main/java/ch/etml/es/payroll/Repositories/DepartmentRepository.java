package ch.etml.es.payroll.Repositories;

import ch.etml.es.payroll.Entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
