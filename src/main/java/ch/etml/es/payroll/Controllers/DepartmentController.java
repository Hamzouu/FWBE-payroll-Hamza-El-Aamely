package ch.etml.es.payroll.Controllers;

import ch.etml.es.payroll.Entities.Department;
import ch.etml.es.payroll.Services.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartmentEmployees(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> employeeIds = body.get("employees");
        Department updatedDepartment = departmentService.updateDepartmentEmployees(id, employeeIds);
        return ResponseEntity.ok(updatedDepartment);
    }
}
