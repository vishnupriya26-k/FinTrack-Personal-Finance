
package Fintrack.controller;

import Fintrack.entity.User;
import Fintrack.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService service;

    public AuthController(UserService service) {
        this.service = service;
    }

    // Register
    @PostMapping("/register")
    public String register(@RequestBody User user) {

        service.register(user);

        return "Registration successful";
    }

    // Login
    @PostMapping("/login")
    public User login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        User user = service.login(
                request.email(),
                request.password()
        );

        // Store logged-in user's ID in server-side session
        session.setAttribute("USER_ID", user.getId());

        return user;
    }

    // Check logged-in user
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(HttpSession session) {

        Long userId = (Long) session.getAttribute("USER_ID");

        if (userId == null) {
            throw new RuntimeException("User not logged in");
        }

        return Map.of("userId", userId);
    }

    // Logout
    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "Logged out successfully";
    }

    public record LoginRequest(String email, String password) {
    }
}
