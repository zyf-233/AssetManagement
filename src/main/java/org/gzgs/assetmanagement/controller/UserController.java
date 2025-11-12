package org.gzgs.assetmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.gzgs.assetmanagement.model.req.RegisterUserReq;
import org.gzgs.assetmanagement.model.vo.ResponseVO;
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
    public ResponseEntity<ResponseVO<Object>> login(@Parameter(description = "登录请求参数", required = true) @RequestBody Map<String, String> loginRequest) {
        return userService.authenticateUser(loginRequest);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账")
    public ResponseEntity<ResponseVO<Object>> register(@Parameter(description = "注册用户信息", required = true) @RequestBody RegisterUserReq registerUserReq) {
        return userService.registerUser(registerUserReq);
    }

    // 移除了@RequireRole注解，因为将使用Spring Security进行权限控制
    @GetMapping("/user/reset")
    @Operation(summary = "重置所有用户密", description = "将所有用户的密码重置为默认密码，仅限总经理和超级管理员调")
    public ResponseEntity<ResponseVO<Object>> reset() {
        // 调用服务层方法重置所有用户密码
        userService.resetAllUserPasswords();

        return ResponseVO.success("密码重置成功");
    }
}
