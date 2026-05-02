package com.xzzixtt.zwmusic.service;

import com.xzzixtt.zwmusic.entity.request.RegisterRequest;
import com.xzzixtt.zwmusic.entity.request.LoginRequest;
import com.xzzixtt.zwmusic.entity.respond.LoginRespond;

public interface UserService {

    String register(RegisterRequest registerRequest);
    String delete(LoginRequest loginRequest);
    LoginRespond login(LoginRequest loginRequest);
}
