package com.xzzixtt.zwmusic.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xzzixtt.zwmusic.entity.request.RegisterRequest;
import com.xzzixtt.zwmusic.entity.dao.User;
import com.xzzixtt.zwmusic.entity.request.LoginRequest;
import com.xzzixtt.zwmusic.entity.respond.LoginRespond;
import com.xzzixtt.zwmusic.exception.BusinessException;
import com.xzzixtt.zwmusic.mapper.UserMapper;
import com.xzzixtt.zwmusic.service.UserService;
import com.xzzixtt.zwmusic.utils.JwtUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private JwtUtil jwtUtil;
    String message="";

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String register(RegisterRequest registerRequest) {
        if (isUsernameExists(registerRequest.getUsername())){
            message="用户名已经使用";
            return message;
        }
        User user=User.builder()
                .username(registerRequest.getUsername())
                .password(registerRequest.getPassword())
                .nickname(registerRequest.getNickname())
                .email(registerRequest.getEmail())
                .qq(registerRequest.getQq())
                .registerTime(Instant.now().getEpochSecond())
                .isDelete(false)
                .build();
        userMapper.insert(user);
        message="注册成功";
        return message;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String delete(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String inputPassword = loginRequest.getPassword();
        if (username == null || username.trim().isEmpty() || inputPassword == null || inputPassword.trim().isEmpty()) {
            message = "用户名和密码不能为空";
            log.warn("删除用户失败，原因：用户名/密码为空，传入参数：{}", loginRequest);
            return message;
        }

        // 2. 根据用户名查询**完整用户信息**（替代原exists冗余查询，一次查询多用）
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        // 3. 场景1：用户不存在
        if (user == null) {
            message = "用户不存在";
            log.warn("删除用户失败，原因：用户不存在，用户名：{}", username);
            return message;
        }

        String dbPassword = user.getPassword();
        if (!dbPassword.equals(inputPassword)) { // 明文对比（加密场景需修改此步）
            message = "密码错误，删除失败";
            log.warn("删除用户失败，原因：密码不匹配，用户名：{}", username);
            return message;
        }

        // 5. 场景2：用户名+密码匹配，执行删除操作
        int deleteCount = userMapper.delete(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        // 6. 验证删除执行结果（避免因数据库异常导致的删除失败）
        if (deleteCount > 0) {
            message = "删除成功";
            log.info("用户删除成功，用户名：{}，受影响行数：{}", username, deleteCount);
        } else {
            message = "删除失败，数据库执行异常";
            log.error("用户删除失败，原因：数据库执行无受影响行，用户名：{}", username);
        }
        return message;
    }

    @Override
    public LoginRespond login(LoginRequest loginRequest) {
        LoginRespond loginRespond=new LoginRespond();
        // 1. 校验用户名是否存在
        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class)
                .eq(User::getUsername, loginRequest.getUsername());
        if (!userMapper.exists(queryWrapper)) {
            throw new BusinessException("用户名不存在，请先注册"); // 抛异常，全局处理器捕获
        }

        // 2. 查询用户完整信息（包含密码、状态等）
        User user = userMapper.selectOne(queryWrapper);

        // 3. 校验用户状态：是否被逻辑删除（已注销）
        if (user.getIsDelete()) {
            throw new BusinessException("该用户已注销，无法登录");
        }

        // 注意：参数1=前端传入的明文密码，参数2=数据库存储的密文密码
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new BusinessException("密码错误，请重新输入");
        }

        // 5. 登录成功，生成JWT令牌（可携带扩展信息，方便后续接口使用）
        Map<String, Object> jwtClaims = new HashMap<>();
        jwtClaims.put("username", user.getUsername()); // 携带用户名
        jwtClaims.put("userId", user.getId());         // 携带用户ID
        // 调用JWT工具类生成令牌（以用户ID为核心标识，过期时间由配置文件控制）
        String jwtToken = jwtUtil.generateToken(user.getId(), jwtClaims);
        loginRespond.setNickname(user.getNickname());
        loginRespond.setToken(jwtToken);
        loginRespond.setUsername(user.getUsername());
        loginRespond.setQq(user.getQq());
        log.info("用户登录成功，用户名：{}，用户ID：{}", loginRequest.getUsername(), user.getId());
        return loginRespond; // 返回JWT令牌，供前端后续请求携带
    }

    public boolean isUsernameExists(String username) {
        return userMapper.exists(Wrappers.lambdaQuery(User.class).eq(User::getUsername, username));
    }
}