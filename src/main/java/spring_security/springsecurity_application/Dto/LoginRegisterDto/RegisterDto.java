package spring_security.springsecurity_application.Dto.LoginRegisterDto;

public record RegisterDto(
        String empName ,
        String empEmail,
        String password,
        int amount
) {
}
