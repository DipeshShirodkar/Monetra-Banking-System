
package spring_security.springsecurity_application.Controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import spring_security.springsecurity_application.Dto.AuditTableDto.ResponseMoneyDto;
import spring_security.springsecurity_application.Dto.LoginRegisterDto.ResponseDto;
import spring_security.springsecurity_application.Service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Current authenticated user's account details
    @GetMapping("/profile")
    public ResponseDto profile(Authentication authentication) {
        return userService.profile(authentication.getName());
    }

    // Check balance
    @GetMapping("/balance")
    public int balance(Authentication authentication) {

        return userService.checkBalance(authentication.getName());
    }

    // Deposit money
    @PostMapping("/deposit/{amount}")
    public int deposit(
            @PathVariable int amount,
            Authentication authentication) {

        return userService.depositMoney(
                authentication.getName(), amount);
    }

    // Withdraw money
    @PostMapping("/withdraw/{amount}")
    public int withdraw(
            @PathVariable int amount,
            Authentication authentication) {

        return userService.withdrawMoney(
                authentication.getName(), amount);
    }

    // Transfer money
    @PostMapping("/transfer/{fromId}/{toId}/{amount}")
    public ResponseMoneyDto transfer(
            @PathVariable int fromId,
            @PathVariable int toId,
            @PathVariable int amount,
            Authentication authentication) {

        return userService.transferMoney(
                authentication.getName(),
                fromId,
                toId,
                amount
        );
    }

    // Transaction history
    @GetMapping("/history")
    public List<ResponseMoneyDto> history(
            Authentication authentication) {

        return userService.transactionHistory(
                authentication.getName());
    }
}
