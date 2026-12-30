package spring_security.springsecurity_application.Dto.Employe;

public record EmployeeResponseDto(
        Long id,
        String empName,
        String empEmail,
        String role,
        int amount
) {
}
