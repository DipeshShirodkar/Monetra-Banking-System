package spring_security.springsecurity_application.Controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.LoginDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.RegisterDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.ResponseDto;
import spring_security.springsecurity_application.Service.EmployeService;
import spring_security.springsecurity_application.Service.JwtService;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final EmployeService employeService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationmanager;

    public AuthController(EmployeService employeService, JwtService jwtServvice, AuthenticationManager authenticationmanager) {
        this.employeService = employeService;
        this.jwtService = jwtServvice;
        this.authenticationmanager = authenticationmanager;
    }

    @PostMapping("/register")
    public ResponseDto register(@RequestBody RegisterDto registerDto){
        return employeService.register(registerDto);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto loginDto){

        authenticationmanager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.empName(),
                        loginDto.password()
                )
        );

        return jwtService.generateToken(loginDto.empName());
    }
}
