package spring_security.springsecurity_application.Service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import spring_security.springsecurity_application.Entity.Employe;
import spring_security.springsecurity_application.Exception.CustomeException;
import spring_security.springsecurity_application.Repo.EmployeRepo;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeRepo employeRepo;

    public CustomUserDetailsService(EmployeRepo employeRepo) {
        this.employeRepo = employeRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String empName){
        // FINDING  USERNAME
        Employe emp = employeRepo.findByEmpName(empName)
                .orElseThrow(() -> new CustomeException("EMPLOYEE NOT FOUND"));

        //return SQL DATA -> JAVA OBJECTS
        return User.builder()
                .username(emp.getEmpName())
                .password(emp.getPassword())
                .roles(emp.getRole())
                .build();

    }
}
