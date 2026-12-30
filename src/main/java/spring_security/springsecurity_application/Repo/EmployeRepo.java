package spring_security.springsecurity_application.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import spring_security.springsecurity_application.Entity.Employe;

import java.util.Optional;

public interface EmployeRepo extends JpaRepository<Employe,Long> {


    Optional<Employe> findByEmpName(String empName);
    Optional<Employe> findByEmpEmail(String empEmail);

    Boolean existsByEmpEmail(String empEmail);
    Boolean existsByEmpName(String empName);


    boolean existsByEmpNameAndIdNot(String empName, Long id);
    boolean existsByEmpEmailAndIdNot(String empEmail, Long id);

    long countByRole(String role);


}
