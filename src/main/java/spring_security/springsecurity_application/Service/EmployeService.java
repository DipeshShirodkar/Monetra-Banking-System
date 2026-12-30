package spring_security.springsecurity_application.Service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.RegisterDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.ResponseDto;
import spring_security.springsecurity_application.Entity.Employe;
import spring_security.springsecurity_application.Exception.CustomeException;
import spring_security.springsecurity_application.Mapper.EmployeMapper;
import spring_security.springsecurity_application.Repo.EmployeRepo;

@Service
public class EmployeService {
    private final EmployeMapper employeMapper;
    private final EmployeRepo employeRepo;
    private final PasswordEncoder passwordEncoder;

    public EmployeService(EmployeMapper employeMapper, EmployeRepo employeRepo, PasswordEncoder passwordEncoder) {
        this.employeMapper = employeMapper;
        this.employeRepo = employeRepo;
        this.passwordEncoder = passwordEncoder;
    }

// REGISTER
    public ResponseDto register(RegisterDto registerDto) {

        if(employeRepo.existsByEmpName(registerDto.empName())){
            throw new CustomeException("USERNAME ALREADY EXISTS");
        }

        if (employeRepo.existsByEmpEmail(registerDto.empEmail())) {
            throw new CustomeException("EMAIL ALREADY EXISTS");
        }

        Employe emp = employeMapper.toEntity(registerDto);
        emp.setPassword(passwordEncoder.encode(registerDto.password()));
        emp.setRole("USER");
        Employe saved = employeRepo.save(emp);
        return employeMapper.toDto(saved);
    }
}
