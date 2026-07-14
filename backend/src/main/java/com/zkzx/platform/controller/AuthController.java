package com.zkzx.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.BusinessException;
import com.zkzx.platform.dto.LoginRequest;
import com.zkzx.platform.entity.User;
import com.zkzx.platform.mapper.UserMapper;
import com.zkzx.platform.security.AuthContext;
import com.zkzx.platform.security.JwtUtil;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username())
                .eq(User::getStatus, 1));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return ApiResponse.success(Map.of(
                "token", token,
                "userInfo", Map.of("id", user.getId(), "username", user.getUsername(), "role", user.getRole())
        ));
    }

    @GetMapping("/user/info")
    public ApiResponse<Object> info() {
        return ApiResponse.success(AuthContext.get());
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.success();
    }
}
