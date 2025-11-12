package org.gzgs.assetmanagement.config;

import io.jsonwebtoken.security.Keys;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret;
    private Long expiration;

    @Bean
    public SecretKey jwtSecretKey() {
        // 使用固定的密钥，确保应用重启后Token仍然有效
        byte[] secretBytes = secret.getBytes();
        // 确保密钥长度足够
        byte[] keyBytes = new byte[64]; // 512 bits for HS512
        System.arraycopy(secretBytes, 0, keyBytes, 0, Math.min(secretBytes.length, keyBytes.length));
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
