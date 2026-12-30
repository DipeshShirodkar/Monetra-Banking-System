package spring_security.springsecurity_application.Dto.LoginRegisterDto;


public record ResponseDto(
        Long id,
        String empName,
        String email,
        int amount
) {
}

