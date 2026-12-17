package com.library.security;

import com.library.common.BusinessException;
import com.library.common.ResultEnum;
import com.library.config.LibraryProperties;
import com.library.entity.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtUtils {

    private final LibraryProperties properties;

    public String create(SysUser user) {
        long expireAt = System.currentTimeMillis() + properties.getJwtExpireHours() * 3600_000L;
        return Jwts.builder()
                .setSubject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .claim("realName", user.getRealName())
                .setExpiration(new Date(expireAt))
                .signWith(SignatureAlgorithm.HS256, properties.getJwtSecret().getBytes(StandardCharsets.UTF_8))
                .compact();
    }

    public LoginUser parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(properties.getJwtSecret().getBytes(StandardCharsets.UTF_8))
                    .parseClaimsJws(token)
                    .getBody();
            LoginUser user = new LoginUser();
            user.setUserId(Long.valueOf(claims.getSubject()));
            user.setUsername(claims.get("username", String.class));
            user.setRole(claims.get("role", String.class));
            user.setRealName(claims.get("realName", String.class));
            return user;
        } catch (ExpiredJwtException ex) {
            throw new BusinessException(ResultEnum.TOKEN_TIMEOUT);
        } catch (Exception ex) {
            throw new BusinessException(ResultEnum.TOKEN_ERROR);
        }
    }
}
