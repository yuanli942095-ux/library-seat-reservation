package com.library.security;

import lombok.Data;

@Data
public class LoginUser {

    private Long userId;
    private String username;
    private String role;
    private String realName;
}
