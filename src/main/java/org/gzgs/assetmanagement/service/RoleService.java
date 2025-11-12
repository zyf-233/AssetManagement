package org.gzgs.assetmanagement.service;

import org.springframework.stereotype.Service;

/**
 * 角色相关的业务逻辑服务类
 */
@Service
public class RoleService {

    /**
     * 检查用户是否具有指定角色。<br>
     *
     * @param userRoles     用户拥有的角色ID数组。
     * @param requiredRole  检查的目标角色ID。
     * @return 如果用户拥有指定角色，则返回 {@code true}，否则返回 {@code false}。
     */
    public boolean hasRole(Integer[] userRoles, int requiredRole) {
        if (userRoles == null) {
            return false;
        }
        for (int role : userRoles) {
            if (role == requiredRole) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查用户是否具有指定角色列表中的任一角色。<br>
     *
     * @param userRoles     用户拥有的角色ID数组。
     * @param requiredRoles 检查的目标角色ID数组（可变参数）。
     * @return 如果用户拥有指定角色中的任意一个，则返回 {@code true}，否则返回 {@code false}。
     */
    public boolean hasAnyRole(Integer[] userRoles, int... requiredRoles) {
        if (userRoles == null || requiredRoles == null) {
            return false;
        }
        for (int role : userRoles) {
            for (int requiredRole : requiredRoles) {
                if (role == requiredRole) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 根据角色ID获取角色名称。<br>
     *
     * @param roleId 角色ID。
     * @return 对应的角色名称，如果ID未知则返回 "未知角色"。
     */
    public String getRoleNameById(int roleId) {
        switch (roleId) {
            case 4: return "总经理";
            case 10: return "集团资产管理员";
            case 11: return "部门资产管理员";
            case 12: return "综合部门主管领导";
            case 13: return "部门各级领导";
            case 14: return "超级管理员";
            case 15: return "综合管理部资产管理员";
            default: return "未知角色";
        }
    }
}
