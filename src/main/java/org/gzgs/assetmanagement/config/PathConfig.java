package org.gzgs.assetmanagement.config;

import java.util.List;

/**
 * 路径配置类，统一管理公共路径和需要特殊处理的路径
 */
public class PathConfig {
    
    /**
     * 公共接口路径列表 - 这些路径不需要JWT验证和角色检查
     */
    public static final List<String> PUBLIC_PATHS = List.of(
        "/api/login",
        "/api/sysUser/create",
        "/api/user/reset"
    );
    
    /**
     * Swagger相关路径前缀 - 这些路径也不需要JWT验证和角色检查
     */
    public static final List<String> SWAGGER_PATH_PREFIXES = List.of(
        "/doc.html",
        "/swagger-ui/",
        "/webjars/",
        "/swagger-resources/",
        "/v3/api-docs/",
        "/v3/api-docs"  // 添加不带斜杠的版本
    );
    
    /**
     * 检查给定的路径是否是公共路径
     * @param requestURI 请求URI
     * @return 如果是公共路径返回true，否则返回false
     */
    public static boolean isPublicPath(String requestURI) {
        // 检查精确匹配的公共路径
        if (PUBLIC_PATHS.contains(requestURI)) {
            return true;
        }
        
        // 检查前缀匹配的Swagger路径
        for (String prefix : SWAGGER_PATH_PREFIXES) {
            if (requestURI.startsWith(prefix)) {
                return true;
            }
        }
        
        return false;
    }
}