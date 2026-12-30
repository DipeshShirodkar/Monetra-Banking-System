package spring_security.springsecurity_application.Dto.AuditTableDto;

public record RequestMoneyDto(
        int fromAccountId,
        int toAccountId,
        int amount
) {
}
