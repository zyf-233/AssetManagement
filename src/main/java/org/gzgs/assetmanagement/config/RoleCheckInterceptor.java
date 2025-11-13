package org.gzgs.assetmanagement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.service.RoleService;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class RoleCheckInterceptor implements HandlerInterceptor {

    private final RoleService roleService;

    public RoleCheckInterceptor(RoleService roleService) {
        this.roleService = roleService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理方法级别的处理器
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 获取请求基本信息
        String requestURI = request.getRequestURI();
        
        // 允许特定的公共接口不需要角色验证
        if (PathConfig.isPublicPath(requestURI)) {
            log.info("公共接口，跳过角色验证: {}", requestURI);
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        
        // 如果方法上没有RequireRole注解，则检查类上是否有
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        
        // 如果没有RequireRole注解，则允许访问
        if (requireRole == null) {
            return true;
        }

        try {
            // 打印request的所有属性用于调试
            Map<String, Object> requestAttributes = new HashMap<>();
            Enumeration<String> attributeNames = request.getAttributeNames();
            while (attributeNames.hasMoreElements()) {
                String name = attributeNames.nextElement();
                requestAttributes.put(name, request.getAttribute(name));
            }
            log.debug("Request attributes: {}", requestAttributes);

            // 从请求属性中获取已经解析过的用户角色信息
            List<Integer> roleIds = (List<Integer>) request.getAttribute("roleIds");
            
            if (roleIds == null) {
                sendErrorResponse(response, "用户角色信息缺失");
                return false;
            }
            
            Integer[] userRoles = roleIds.toArray(new Integer[0]);
            int[] requiredRoles = requireRole.value();

            // 检查用户是否具有所需角色之一
            if (requiredRoles.length == 0 || roleService.hasAnyRole(userRoles, requiredRoles)) {
                return true;
            } else {
                sendErrorResponse(response, "权限不足，无法访问该资源");
                return false;
            }
        } catch (Exception e) {
            log.error("角色权限校验失败: {}", e.getMessage(), e);
            sendErrorResponse(response, "权限校验异常");
            return false;
        }
    }

    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", HttpServletResponse.SC_FORBIDDEN);
        errorResponse.put("message", message);
        errorResponse.put("data", null);
        
        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}