package org.gzgs.assetmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.gzgs.assetmanagement.config.RequireRole;
import org.gzgs.assetmanagement.model.requests.RegisterUserReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "用户管理模块")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码进行登录验证，成功后返回JWT Token")
    public ResponseEntity<ResponseRes<Object>> login(@Parameter(description = "登录请求参数", required = true) @RequestBody Map<String, String> loginRequest) {
        return userService.authenticateUser(loginRequest);
    }

    @PostMapping("/sysUser/create")
    @Operation(summary = "添加用户", description = "添加新用户，即注册")
    @RequireRole({4, 14}) // 只有总经理和超级管理员可以创建用户
    public ResponseEntity<ResponseRes<Object>> register(@Parameter(description = "添加用户信息", required = true) @RequestBody RegisterUserReq registerUserReq) {
        return userService.registerUser(registerUserReq);
    }

    @GetMapping("/user/reset")
    @Operation(summary = "重置所有用户密码", description = "将所有用户的密码重置为默认密码，因为数据库原本的sql脚本用的是MP5加密，现在改为了 JBcrypt 加密")
    public ResponseEntity<ResponseRes<Object>> reset() {
        // 调用服务层方法重置所有用户密码为 JBcrypt 加密后的密码
        userService.resetAllUserPasswords();

        return ResponseRes.success("密码重置成功");
    }
}