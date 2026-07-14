package com.zkzx.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zkzx.platform.common.ApiResponse;
import com.zkzx.platform.common.PageResult;
import com.zkzx.platform.entity.User;
import com.zkzx.platform.mapper.UserMapper;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserMapper mapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<PageResult<User>> list(String username, String role, Integer status,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<User>()
                .like(username != null && !username.isBlank(), User::getUsername, username)
                .eq(role != null && !role.isBlank(), User::getRole, role)
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreatedAt);
        Page<User> result = mapper.selectPage(Page.of(page, size), query);
        result.getRecords().forEach(user -> user.setPassword(null));
        return ApiResponse.success(new PageResult<>(result.getTotal(), page, size, result.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<User> detail(@PathVariable Long id) {
        User user = mapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return ApiResponse.success(user);
    }

    @PostMapping
    public ApiResponse<User> create(@RequestBody User entity) {
        entity.setPassword(passwordEncoder.encode(entity.getPassword()));
        mapper.insert(entity);
        entity.setPassword(null);
        return ApiResponse.success(entity);
    }

    @PutMapping("/{id}")
    public ApiResponse<User> update(@PathVariable Long id, @RequestBody User entity) {
        entity.setId(id);
        entity.setPassword(null);
        mapper.updateById(entity);
        User user = mapper.selectById(id);
        user.setPassword(null);
        return ApiResponse.success(user);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mapper.deleteById(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String password = body == null ? "123456" : body.getOrDefault("password", "123456");
        User user = new User();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(password));
        mapper.updateById(user);
        return ApiResponse.success();
    }
}
