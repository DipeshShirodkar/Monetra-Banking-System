package spring_security.springsecurity_application.Dto.AuditTableDto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ResponseMoneyDto(
        int fromAccountId,
        int toAccountId,
        int amount,
        LocalDate localDate,
        LocalTime localTime
) {
}
