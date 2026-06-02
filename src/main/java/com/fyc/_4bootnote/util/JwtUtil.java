package com.fyc._4bootnote.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT 工具类 —— 通行证的办证处 🪪
 */
@Component
public class JwtUtil {

    // 密钥：必须 >= 32 个字符（256位），正式项目放配置文件！
    private final String SECRET_STRING = "MySuperSecretKeyForJWT2026MustBe32CharsLong!!";

    // 用密钥字符串生成 HMAC-SHA 密钥对象
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());

    // 过期时间：24小时（毫秒）
    private final long EXPIRATION = 24 * 60 * 60 * 1000;


    /**
     * 1️⃣ 生成 Token（办证）
     */
    public String generateToken(Long userId, String username) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("username", username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SECRET_KEY)
                .compact();
    }


    /**
     * 2️⃣ 从 Token 中取出用户ID（读卡）
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return Long.parseLong(claims.getSubject());
    }


    /**
     * 3️⃣ 校验 Token 是否有效（安检）
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(SECRET_KEY)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
