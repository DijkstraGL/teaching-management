package com.teaching.controller;

import com.teaching.common.JwtUtil;
import com.teaching.common.LogOperation;
import com.teaching.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final String adminUsername;
    private final String adminPassword;
    private final JwtUtil jwtUtil;

    /** 登录频率限制：每个 IP 最多连续失败次数 */
    private static final int MAX_FAILED_ATTEMPTS = 5;
    /** 锁定时间（毫秒） */
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000;
    /** 记录每个 IP 的失败次数和时间 */
    private final ConcurrentHashMap<String, FailedAttempt> failedCache = new ConcurrentHashMap<>();

    private static class FailedAttempt {
        int count;
        long firstFailTime;
        long lockUntil;
    }

    public AuthController(@Value("${auth.admin.username}") String adminUsername,
                          @Value("${auth.admin.password}") String adminPassword,
                          JwtUtil jwtUtil) {
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.jwtUtil = jwtUtil;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    @LogOperation(module = "系统认证", action = "登录")
    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");
        String ip = getClientIp(request);

        // 检查是否被锁定
        FailedAttempt attempt = failedCache.computeIfAbsent(ip, k -> new FailedAttempt());
        long now = System.currentTimeMillis();
        if (attempt.lockUntil > now) {
            long remainSeconds = (attempt.lockUntil - now) / 1000;
            return Result.error(429, "登录尝试过于频繁，请 " + remainSeconds + " 秒后再试");
        }

        // 重置过期的失败记录
        if (now - attempt.firstFailTime > LOCK_DURATION_MS) {
            attempt.count = 0;
        }

        if (adminUsername.equals(username) && adminPassword.equals(password)) {
            failedCache.remove(ip); // 登录成功，清除失败记录
            String token = jwtUtil.generateToken(username);
            return Result.ok(Map.of("token", token, "username", username));
        }

        // 记录失败
        if (attempt.count == 0) {
            attempt.firstFailTime = now;
        }
        attempt.count++;
        if (attempt.count >= MAX_FAILED_ATTEMPTS) {
            attempt.lockUntil = now + LOCK_DURATION_MS;
            return Result.error(429, "密码错误次数过多，账号已锁定 15 分钟");
        }
        int remaining = MAX_FAILED_ATTEMPTS - attempt.count;
        return Result.error(401, "用户名或密码错误，还剩 " + remaining + " 次尝试机会");
    }

    @Operation(summary = "校验 Token 有效性")
    @GetMapping("/verify")
    public Result<?> verify(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Result.error(401, "未提供有效的 Token");
        }
        String token = header.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "Token 无效或已过期");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        return Result.ok(Map.of("username", username));
    }
}
