package com.lab.user;

import com.lab.auth.AuthInterceptor;
import com.lab.common.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Controller：HTTP 入口。负责 URL 映射、参数校验、调用 Service、返回 JSON。 */
@RestController
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public record AuthReq(@NotBlank @Size(min = 3, max = 32) String username,
                          @NotBlank @Size(min = 6, max = 64) String password) {}

    @PostMapping("/api/auth/register")
    public Result<User> register(@Valid @RequestBody AuthReq req) {
        return Result.ok(userService.register(req.username(), req.password()));
    }

    @PostMapping("/api/auth/login")
    public Result<Map<String, String>> login(@Valid @RequestBody AuthReq req) {
        return Result.ok(Map.of("token", userService.login(req.username(), req.password())));
    }

    /** 需要登录：userId 由 AuthInterceptor 从 JWT 中解析 */
    @GetMapping("/api/me")
    public Result<User> me(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        return Result.ok(userService.get(userId));
    }

    @GetMapping("/api/health")
    public Result<String> health() {
        return Result.ok("up");
    }
}
