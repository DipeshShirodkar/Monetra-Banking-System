package spring_security.springsecurity_application.Mapper;

import org.springframework.stereotype.Component;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.RegisterDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.ResponseDto;
import spring_security.springsecurity_application.Entity.Employe;

@Component

public class EmployeMapper {

    public ResponseDto toDto(Employe employe){
        return new ResponseDto(
                employe.getId(),
                employe.getEmpName(),
                employe.getEmpEmail(),
                employe.getAmount()
        );
    }

    public Employe toEntity(RegisterDto registerDto){
        return new Employe(
                null,
                registerDto.empName(),
                registerDto.empEmail(),
                registerDto.password(),
                null,
                registerDto.amount());
    }
}
