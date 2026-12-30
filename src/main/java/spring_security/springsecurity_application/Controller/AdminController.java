package spring_security.springsecurity_application.Controller;

import org.springframework.web.bind.annotation.*;
import spring_security.springsecurity_application.Dto.Employe.EmployeeRequestDto;
import spring_security.springsecurity_application.Dto.Employe.EmployeeResponseDto;
import spring_security.springsecurity_application.Dto.Employe.EmployeeUpdateDto;
import spring_security.springsecurity_application.Dto.Employe.RoleUpdateDto;
import spring_security.springsecurity_application.Service.AdminService;

import java.util.List;

@RestController
@RequestMapping("api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public String dashboard(){
        return "WELCOME TO dashboard";
    }

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ADD EMPLOYEE
    @PostMapping("/employees")
    public EmployeeResponseDto addEmployee(
            @RequestBody EmployeeRequestDto dto) {

        return adminService.addmember(dto);
    }

    // VIEW ALL EMPLOYEES
    @GetMapping("/employees")
    public List<EmployeeResponseDto> getAllEmployees() {

        return adminService.getAllEmployees();
    }

    // VIEW EMPLOYEE BY ID
    @GetMapping("/employees/{id}")
    public EmployeeResponseDto getEmployeeById(
            @PathVariable Long id) {

        return adminService.getEmployeeById(id);
    }

    // UPDATE EMPLOYEE
    @PutMapping("/employees/{id}")
    public EmployeeResponseDto updateEmployee(
            @PathVariable Long id,
            @RequestBody EmployeeUpdateDto dto) {

        return adminService.updateEmployee(id, dto);
    }

    // DELETE EMPLOYEE
    @DeleteMapping("/employees/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        return adminService.deleteEmpoyee(id);
    }

    // CHANGE EMPLOYEE ROLE
    @PutMapping("/employees/{id}/role")
    public EmployeeResponseDto changeRole(
            @PathVariable Long id,
            @RequestBody RoleUpdateDto dto) {

        return adminService.changeRole(id, dto);
    }
}

