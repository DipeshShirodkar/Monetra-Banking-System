
package spring_security.springsecurity_application.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring_security.springsecurity_application.Dto.AuditTableDto.RequestMoneyDto;
import spring_security.springsecurity_application.Dto.AuditTableDto.ResponseMoneyDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.ResponseDto;
import spring_security.springsecurity_application.Entity.Employe;
import spring_security.springsecurity_application.Entity.AuditHistory;
import spring_security.springsecurity_application.Repo.EmployeRepo;
import spring_security.springsecurity_application.Repo.AuditRepo;
import spring_security.springsecurity_application.Exception.CustomeException;

@Service
public class UserService {

    private final EmployeRepo employeRepo;
    private final AuditRepo auditRepo;

    public UserService(EmployeRepo employeRepo, AuditRepo auditRepo) {
        this.employeRepo = employeRepo;
        this.auditRepo = auditRepo;
    }

    private Employe getEmployee(String username) {
        return employeRepo.findByEmpName(username)
                .orElseThrow(() -> new CustomeException("USER NOT FOUND"));
    }

    // Current authenticated user's profile for the frontend
    public ResponseDto profile(String username) {
        Employe employe = getEmployee(username);
        return new ResponseDto(
                employe.getId(),
                employe.getEmpName(),
                employe.getEmpEmail(),
                employe.getAmount()
        );
    }

    // Check balance
    public int checkBalance(String username) {
        Employe employe = getEmployee(username);
        return employe.getAmount();
    }

    // Deposit money
    @Transactional
    public int depositMoney(String username, int amount) {

        Employe employe = getEmployee(username);

        if (amount <= 0) {
            throw new CustomeException("Amount must be greater than zero");
        }

        employe.setAmount(employe.getAmount() + amount);
        employeRepo.save(employe);

        return employe.getAmount();
    }

    // Withdraw money
    @Transactional
    public int withdrawMoney(String username, int amount) {

        Employe employe = getEmployee(username);

        if (amount <= 0) {
            throw new CustomeException("Amount must be greater than zero");
        }

        if (amount > employe.getAmount()) {
            throw new CustomeException("Insufficient funds");
        }

        employe.setAmount(employe.getAmount() - amount);
        employeRepo.save(employe);

        return employe.getAmount();
    }

    // Transfer money
    @Transactional
    public ResponseMoneyDto transferMoney(
            String username, int fromAccountId,
            int toAccountId, int amount) {

        // Sender is identified using JWT username
        Employe fromId = getEmployee(username);

        // Verify sender ID belongs to logged-in user
        if (fromId.getId().intValue() != fromAccountId) {
            throw new CustomeException(
                    "You cannot transfer from another account");
        }

        Employe toId = employeRepo.findById((long) toAccountId)
                .orElseThrow(() ->
                        new CustomeException("RECEIVER NOT FOUND"));

        if (amount <= 0) {
            throw new CustomeException("Amount must be greater than zero");
        }

        if (amount > fromId.getAmount()) {
            throw new CustomeException("Insufficient funds");
        }

        if (fromId.getId().equals(toId.getId())) {
            throw new CustomeException(
                    "Cannot transfer money to your own account");
        }

        fromId.setAmount(fromId.getAmount() - amount);
        toId.setAmount(toId.getAmount() + amount);

        employeRepo.save(fromId);
        employeRepo.save(toId);

        // Save transaction history
        AuditHistory history = new AuditHistory();

        history.setFromAccountId(fromId.getId().intValue());
        history.setToAccountId(toId.getId().intValue());
        history.setAmount(amount);

        AuditHistory savedHistory = auditRepo.save(history);

        return new ResponseMoneyDto(
                savedHistory.getFromAccountId(),
                savedHistory.getToAccountId(),
                savedHistory.getAmount(),
                savedHistory.getLocalDate(),
                savedHistory.getLocalTime()
        );
    }

    // Transaction history of logged-in user
    public List<ResponseMoneyDto> transactionHistory(String username) {

        Employe employe = getEmployee(username);

        int id = employe.getId().intValue();

        List<AuditHistory> history =
                auditRepo.findByFromAccountIdOrToAccountId(id, id);

        List<ResponseMoneyDto> response = new ArrayList<>();

        for (AuditHistory transaction : history) {

            ResponseMoneyDto dto = new ResponseMoneyDto(
                    transaction.getFromAccountId(),
                    transaction.getToAccountId(),
                    transaction.getAmount(),
                    transaction.getLocalDate(),
                    transaction.getLocalTime()
            );

            response.add(dto);
        }

        return response;
    }
}
