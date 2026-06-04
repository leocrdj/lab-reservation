package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.dto.LoginDTO;
import com.lab.reservation.dto.RegisterDTO;
import com.lab.reservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO dto) {
        Map<String, Object> data = userService.login(dto);
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestAttribute("userId") Long userId,
                                                     @RequestAttribute("username") String username,
                                                     @RequestAttribute("role") String role) {
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("userId", userId);
        data.put("username", username);
        data.put("role", role);
        return Result.success(data);
    }
}
