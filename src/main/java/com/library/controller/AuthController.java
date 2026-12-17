package com.library.controller;

import com.library.common.CommonResult;
import com.library.dto.LoginRequest;
import com.library.security.AuthGuard;
import com.library.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public CommonResult login(@Valid @RequestBody LoginRequest request) {
        return CommonResult.markSuccess(authService.login(request.getUsername(), request.getPassword()));
    }

    @GetMapping("/profile")
    public CommonResult profile() {
        return CommonResult.markSuccess(authService.profile(AuthGuard.current()));
    }
}
