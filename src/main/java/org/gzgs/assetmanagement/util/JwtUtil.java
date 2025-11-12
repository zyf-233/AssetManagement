package org.gzgs.assetmanagement.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.gzgs.assetmanagement.config.JwtProperties;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * JWT (JSON Web Token) 工具类，用于生成、解析和验证 JWT。
 */
@Component
public class JwtUtil {

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private SecretKey jwtSecretKey; // 假设 SecretKey 已经被正确配置并注入

    /**
     * 生成JWT Token。<br>
     * 包含用户ID和用户角色ID列表作为声明 (claims)。
     *
     * @param userId   用户ID。
     * @param roleIds  用户角色ID列表。
     * @return 生成的JWT Token字符串。
     */
    public String generateToken(Integer userId, List<Integer> roleIds) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("roleIds", roleIds);
        return createToken(claims);
    }

    /**
     * 从Token中获取用户ID。<br>
     *
     * @param token JWT Token字符串。
     * @return 用户ID。
     * @throws IllegalArgumentException 如果Token中的userId不存在或格式不正确。
     */
    public Integer getUserIdFromToken(String token) {
        // 类型转换时，如果 Claims.get("userId") 返回的不是 Integer，会抛出 ClassCastException
        // 建议在此处进行更健壮的类型检查或处理。
        try {
            return (Integer) getAllClaimsFromToken(token).get("userId");
        } catch (ClassCastException e) {
            // 处理userId不是Integer的情况，可能是token被篡改或数据源问题
            // 例如：throw new IllegalArgumentException("Token中用户ID格式不正确", e);
            return null; // 或者根据业务需求返回null或抛出异常
        }
    }

    /**
     * 从Token中获取角色ID列表。<br>
     *
     * @param token JWT Token字符串。
     * @return 角色ID列表。
     * @throws IllegalArgumentException 如果Token中的roleIds不存在或格式不正确。
     */
    public List<Integer> getRoleIdsFromToken(String token) {
        // 类型转换时，如果 Claims.get("roleIds") 返回的不是 List<Integer>，会抛出 ClassCastException
        // 建议在此处进行更健壮的类型检查或处理。
        try {
            return (List<Integer>) getAllClaimsFromToken(token).get("roleIds");
        } catch (ClassCastException e) {
            // 处理roleIds不是List<Integer>的情况
            // 例如：throw new IllegalArgumentException("Token中角色ID列表格式不正确", e);
            return null; // 或者根据业务需求返回null或抛出异常
        }
    }

    /**
     * 验证Token是否过期。<br>
     *
     * @param token JWT Token字符串。
     * @return 如果Token已过期，则返回 {@code true}；否则返回 {@code false}。
     */
    public Boolean isTokenExpired(String token) {
        try {
            final Date expiration = getExpirationDateFromToken(token);
            // 检查过期时间是否早于当前时间
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            // 如果解析时就抛出了ExpiredJwtException，说明Token已过期
            return true;
        } catch (Exception e) {
            // 处理其他可能的解析异常，例如签名无效等
            // return true; // 或者根据需求返回false，表示未过期但可能无效
            return true; // 通常在这种工具类中，任何解析失败都可以视为Token无效/过期
        }
    }

    /**
     * 从Token中获取过期时间。<br>
     *
     * @param token JWT Token字符串。
     * @return Token的过期时间。
     */
    public Date getExpirationDateFromToken(String token) {
        return getAllClaimsFromToken(token).getExpiration();
    }

    /**
     * 从Token中获取所有声明 (claims)。<br>
     * 这个方法是一个私有辅助方法，用于解析JWT并返回其主体内容。
     *
     * @param token JWT Token字符串。
     * @return JWT的所有声明。
     * @throws io.jsonwebtoken.security.SignatureException 如果签名无效。
     * @throws io.jsonwebtoken.MalformedJwtException 如果JWT格式错误。
     * @throws ExpiredJwtException 如果JWT已过期。
     * @throws IllegalArgumentException 如果JWT为空或处理异常。
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(jwtSecretKey) // 使用注入的 SecretKey 进行签名验证
                .build()
                .parseSignedClaims(token)       // 解析JWT
                .getPayload();                  // 获取JWT的主体 (payload)
    }

    /**
     * 创建Token。<br>
     * 这是生成JWT的核心方法。
     *
     * @param claims 包含在JWT中的声明 (Map<String, Object>)。
     * @return 构建完成的JWT Token字符串。
     */
    private String createToken(Map<String, Object> claims) {
        // 计算过期时间：当前时间 + 配置的过期时间（秒）* 1000 (转换为毫秒)
        Date expirationDate = new Date(System.currentTimeMillis() + jwtProperties.getExpiration() * 1000);
        return Jwts.builder()
                .claims(claims)           // 设置JWT的声明
                .signWith(jwtSecretKey)      // 使用SecretKey进行签名
                .expiration(expirationDate) // 设置过期时间
                .issuedAt(new Date(System.currentTimeMillis())) // 设置签发时间为当前时间
                .compact();                  // 压缩并生成Token字符串
    }
}
