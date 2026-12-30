package spring_security.springsecurity_application.Dto.AuditTableDto;

public record WithdrawDeposistDto(
        Long id,
        int amount,
        int balance
) {
}
