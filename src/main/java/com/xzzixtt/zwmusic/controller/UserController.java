package com.xzzixtt.zwmusic.controller;

import com.xzzixtt.zwmusic.entity.Result;
import com.xzzixtt.zwmusic.entity.request.RegisterRequest;
import com.xzzixtt.zwmusic.entity.request.LoginRequest;
import com.xzzixtt.zwmusic.entity.respond.LoginRespond;
import com.xzzixtt.zwmusic.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RequestMapping("/user")
@RestController
public class UserController {
    @Resource
    UserService userService;
    @PostMapping("/register")
    public Result<String> Register(@RequestBody RegisterRequest registerRequest){
        return Result.success(userService.register(registerRequest));
    }
    @PostMapping("/login")
    public Result<LoginRespond> Login(@RequestBody LoginRequest loginRequest){
        return Result.success(userService.login(loginRequest));
    }
    @PostMapping("/delete")
    public Result<String> Delete(@RequestBody LoginRequest loginRequest){
        return Result.success(userService.delete(loginRequest));
    }
}
