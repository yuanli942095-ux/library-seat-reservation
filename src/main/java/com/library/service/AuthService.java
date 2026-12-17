package com.library.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.entity.SysUser;
import com.library.mapper.SysUserMapper;
import com.library.security.JwtUtils;
import com.library.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtils jwtUtils;

    public Map<String, Object> login(String username, String password) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已停用");
        }
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("token", jwtUtils.create(user));
        data.put("user", profile(user));
        return data;
    }

    public Map<String, Object> profile(LoginUser loginUser) {
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return profile(user);
    }

    public Map<String, Object> profile(SysUser user) {
        Map<String, Object> view = new HashMap<String, Object>();
        view.put("id", user.getId());
        view.put("username", user.getUsername());
        view.put("realName", user.getRealName());
        view.put("studentNo", user.getStudentNo());
        view.put("role", user.getRole());
        view.put("creditScore", user.getCreditScore());
        view.put("status", user.getStatus());
        return view;
    }
}
