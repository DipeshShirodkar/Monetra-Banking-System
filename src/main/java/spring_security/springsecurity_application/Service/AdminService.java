package spring_security.springsecurity_application.Service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import spring_security.springsecurity_application.Dto.Employe.EmployeeRequestDto;
import spring_security.springsecurity_application.Dto.Employe.EmployeeResponseDto;
import spring_security.springsecurity_application.Dto.Employe.EmployeeUpdateDto;
import spring_security.springsecurity_application.Dto.Employe.RoleUpdateDto;
import spring_security.springsecurity_application.Entity.Employe;
import spring_security.springsecurity_application.Exception.CustomeException;
import spring_security.springsecurity_application.Mapper.AdminMapper;
import spring_security.springsecurity_application.Repo.EmployeRepo;

import java.util.List;

@Service
public class AdminService {

    private final EmployeRepo employeRepo;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminService(EmployeRepo employeRepo, AdminMapper adminMapper, PasswordEncoder passwordEncoder) {
        this.employeRepo = employeRepo;
        this.adminMapper = adminMapper;
        this.passwordEncoder = passwordEncoder;
    }
// ADD MEMBERS
    public EmployeeResponseDto addmember(EmployeeRequestDto employeeRequestDto){
        if(employeRepo.existsByEmpName(employeeRequestDto.empName())){
            throw new CustomeException("USER  ALREADY EXISTS");
        }

        if(employeRepo.existsByEmpEmail(employeeRequestDto.empEmail())){
            throw new CustomeException("USER ALREADY EXISTS");
        }

        Employe emp = adminMapper.toEntity(employeeRequestDto);
        emp.setPassword(passwordEncoder.encode(employeeRequestDto.password()));
        emp.setRole("USER");
        Employe saveEmp = employeRepo.save(emp);

        return adminMapper.todto(saveEmp);
        }

// GET ALL MEMBERS *
    public List<EmployeeResponseDto> getAllEmployees(){

            List<Employe> employees = employeRepo.findAll();
            return employees.stream().map(adminMapper::todto).toList();
        }

// GET MEMBER BY ID
    public EmployeeResponseDto getEmployeeById(Long id){

        Employe emp = employeRepo.findById(id).
                orElseThrow(() -> new CustomeException("EMPLOYE NOT FOUND"));
        return adminMapper.todto(emp);
        }

//UPDATING MEMBER
    public EmployeeResponseDto updateEmployee(Long id , EmployeeUpdateDto employeeUpdateDto){
        Employe emp = employeRepo.findById(id)
                .orElseThrow(() -> new CustomeException("EMPLOYE NOT FOUND"));

// Check whether the employee name already exists for another employee, excluding the current employee.
        if(employeRepo.existsByEmpNameAndIdNot(employeeUpdateDto.empName(), id)) {
            throw new CustomeException("USER ALREADY EXISTS");
        }

        if(employeRepo.existsByEmpEmailAndIdNot(employeeUpdateDto.empEmail(), id)) {
            throw new CustomeException("USER EMAIL ALREADY EXISTS");
        }

        emp.setEmpName(employeeUpdateDto.empName());
        emp.setEmpEmail(employeeUpdateDto.empEmail());

        return adminMapper.todto(employeRepo.save(emp));
    }

//DELETING MEMBERS
    public String deleteEmpoyee(Long id){
        Employe emp = employeRepo.findById(id)
                .orElseThrow(() -> new CustomeException("EMPLOYE NOT FOUND"));

        if ("ADMIN".equals(emp.getRole())
                && employeRepo.countByRole("ADMIN") == 1) {
            throw new CustomeException(
                    "Cannot delete the last ADMIN account");
        }
        employeRepo.delete(emp);
        return "DELETED";
    }

// UPDATING MEMBERS ROLES
    public EmployeeResponseDto changeRole(Long id , RoleUpdateDto roleUpdateDto){
        Employe emp = employeRepo.findById(id)
                .orElseThrow(() -> new CustomeException("EMPLOYE NOT FOUND"));

        String role = roleUpdateDto.role().toUpperCase();
// SINCE WE ONLY HAVE ADMIN and USER
        if (!role.equals("ADMIN") && !role.equals("USER")) {
            throw new CustomeException("INVALID ROLE");
        }

// SINCE WE DONT WANT TO DELETE 1ST ADMIN
        if (emp.getRole().equals("ADMIN")) {

            if (role.equals("USER")) {

                if (employeRepo.countByRole("ADMIN") == 1) {
                    throw new CustomeException("Cannot remove last ADMIN");
                }
            }
        }

        emp.setRole(role);


        return adminMapper.todto(employeRepo.save(emp));
    }

    }





