package com.example.opinion.service;

import com.example.opinion.dto.LoginRequest;
import com.example.opinion.dto.LoginResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final Map<String, String[]> users = new HashMap<>();

    public AuthService() {
        users.put("admin", new String[]{"admin123", "管理员", "系统管理员"});
        users.put("teacher", new String[]{"123456", "教师", "演示教师"});
        users.put("analyst", new String[]{"analyst123", "分析师", "舆情分析员"});
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return new LoginResponse(false, "", "", "", "", "请输入用户名和密码");
        }

        String[] userInfo = users.get(request.getUsername());
        if (userInfo == null || !userInfo[0].equals(request.getPassword())) {
            return new LoginResponse(false, "", "", "", "", "用户名或密码错误");
        }

        String token = "demo-token-" + request.getUsername();
        return new LoginResponse(true, token, request.getUsername(), userInfo[1], userInfo[2], "登录成功");
    }
}
