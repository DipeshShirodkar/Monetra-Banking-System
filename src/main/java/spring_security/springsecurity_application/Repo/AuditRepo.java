package spring_security.springsecurity_application.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import spring_security.springsecurity_application.Entity.AuditHistory;

import java.util.List;

public interface AuditRepo extends JpaRepository<AuditHistory , Long> {


    List<AuditHistory> findByFromAccountIdOrToAccountId(
            int fromAccountId, int toAccountId);

}