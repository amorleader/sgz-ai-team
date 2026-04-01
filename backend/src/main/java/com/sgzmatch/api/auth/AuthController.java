package com.sgzmatch.api.auth;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.models.entity.UserAccount;
import com.sgzmatch.security.JwtService;
import com.sgzmatch.services.auth.UserAccountService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {

    private final UserAccountService userAccountService;
    private final JwtService jwtService;

    public AuthController(UserAccountService userAccountService, JwtService jwtService) {
        this.userAccountService = userAccountService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@RequestBody RegisterRequest request) {
        UserAccount user = userAccountService.register(request.username(), request.email(), request.password());
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return ApiResponse.ok(new AuthResponse(token, "Bearer", 86400));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody LoginRequest request) {
        UserAccount user = userAccountService.login(request.username(), request.password());
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return ApiResponse.ok(new AuthResponse(token, "Bearer", 86400));
    }

    public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 64) String username,
        String email,
        @NotBlank @Size(min = 8, max = 64) String password
    ) { }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) { }

    public record AuthResponse(String accessToken, String tokenType, int expiresIn) { }
}
