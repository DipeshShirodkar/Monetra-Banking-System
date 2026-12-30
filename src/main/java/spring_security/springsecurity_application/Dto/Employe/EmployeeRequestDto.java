package spring_security.springsecurity_application.Dto.Employe;

public record EmployeeRequestDto(
        String empName,
        String empEmail,
        String password,
        int amount
) {
}
