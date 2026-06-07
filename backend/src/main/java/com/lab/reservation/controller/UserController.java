package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.dto.LoginDTO;
import com.lab.reservation.dto.RegisterDTO;
import com.lab.reservation.entity.User;
import com.lab.reservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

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
        User user = userService.getUserById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("avatar", user.getAvatar());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> updateUserInfo(@RequestAttribute("userId") Long userId,
                                                        @RequestBody Map<String, String> body) {
        String realName = body.get("realName");
        String avatar = body.get("avatar");
        userService.updateUserInfo(userId, realName, avatar);
        // 返回更新后的用户信息
        User user = userService.getUserById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("avatar", user.getAvatar());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestAttribute("userId") Long userId,
                                                      @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + ext;

            // 保存文件
            File dir = new File(uploadDir, "avatars");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(dir, filename);
            file.transferTo(dest);

            // 返回访问路径
            String avatarUrl = "/uploads/avatars/" + filename;
            // 更新用户头像
            userService.updateUserInfo(userId, null, avatarUrl);

            Map<String, String> data = new HashMap<>();
            data.put("url", avatarUrl);
            return Result.success(data);
        } catch (IOException e) {
            log.error("文件上传失败: uploadDir={}, error={}", uploadDir, e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
