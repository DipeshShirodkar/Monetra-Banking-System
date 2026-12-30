package spring_security.springsecurity_application.Mapper;

import org.springframework.stereotype.Component;
import spring_security.springsecurity_application.Dto.Employe.EmployeeRequestDto;
import spring_security.springsecurity_application.Dto.Employe.EmployeeResponseDto;
import spring_security.springsecurity_application.Entity.Employe;
@Component
public class AdminMapper {

    public Employe toEntity(EmployeeRequestDto employeeRequestDto){
        return new Employe(
                null,
                employeeRequestDto.empName(),
                employeeRequestDto.empEmail(),
                employeeRequestDto.password(),
                null,
                employeeRequestDto.amount()
        );
    }

    public EmployeeResponseDto todto (Employe emp){
        return new EmployeeResponseDto(
                emp.getId(),
                emp.getEmpName(),
                emp.getEmpEmail(),
                emp.getRole(),
                emp.getAmount()
        );
    }
}
