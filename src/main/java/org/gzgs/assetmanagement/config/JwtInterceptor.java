package org.gzgs.assetmanagement.config;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求基本信息
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String clientIP = getClientIP(request);
        
        log.info("JWT拦截器处理请求: {} {} from {}", method, requestURI, clientIP);
        // 允许OPTIONS预检请求通过
        if ("OPTIONS".equalsIgnoreCase(method)) {
            log.info("OPTIONS预检请求，跳过JWT验证: {} {}", method, requestURI);
            return true;
        }

        // 允许特定的公共接口不需要token验证
        if (PathConfig.isPublicPath(requestURI)) {
            log.info("公共接口，跳过JWT验证: {}", requestURI);
            return true;
        }

        // 从请求头中获取token
        String token = request.getHeader("Authorization");

        // 检查token是否存在
        if (token == null || !token.startsWith("Bearer ")) {
            log.warn("JWT验证失败 - 缺少或无效的Authorization头: {} {} from {}", method, requestURI, clientIP);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"缺少或无效的访问令牌\",\"data\":null}");
            return false;
        }

        // 去掉Bearer前缀，获取真实的token
        token = token.substring(7);

        try {
            // 验证token是否过期
            if (jwtUtil.isTokenExpired(token)) {
                log.warn("JWT验证失败 - 令牌已过期: {} {} from {}", method, requestURI, clientIP);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"访问令牌已过期\",\"data\":null}");
                return false;
            }
            
            // 解析用户ID和角色信息并存储到请求属性中，供后续拦截器使用
            Integer userId = jwtUtil.getUserIdFromToken(token);
            List<Integer> roleIds = jwtUtil.getRoleIdsFromToken(token);
            
            request.setAttribute("userId", userId);
            request.setAttribute("roleIds", roleIds);
            BaseContext.setCurrentRoleId(roleIds);
            BaseContext.setCurrentId(userId);
            
        } catch (ExpiredJwtException e) {
            log.warn("JWT验证失败 - 令牌已过期(异常): {} {} from {}, token: {}", method, requestURI, clientIP, token);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"访问令牌已过期\",\"data\":null}");
            return false;
        } catch (Exception e) {
            log.error("JWT验证失败 - 无效的令牌: {} {} from {}, token: {}, error: {}", method, requestURI, clientIP, token, e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"无效的访问令牌\",\"data\":null}");
            return false;
        }

        log.info("JWT验证通过: {} {} from {}", method, requestURI, clientIP);
        // token验证通过，继续处理请求
        return true;
    }
    
    /**
     * 获取客户端真实IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 对于X-Forwarded-For，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
}