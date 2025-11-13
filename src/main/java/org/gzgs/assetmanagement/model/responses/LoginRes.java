package org.gzgs.assetmanagement.model.responses;

import lombok.Data;
import org.gzgs.assetmanagement.model.dtos.PermissionDTO;
import org.gzgs.assetmanagement.model.dtos.RoleDTO;

import java.util.List;

/**
 * 登录响应数据传输对象
 * 用于封装用户登录成功后的响应数据
 */
@Data
public class LoginRes {
    /**
     * 访问令牌
     */
    private String token;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户ID
     */
    private Integer id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户头像URL
     */
    private String icon;
    
    /**
     * 部门ID
     */
    private Integer departmentId;
    
    /**
     * 部门名称
     */
    private String departmentName;
    
    /**
     * 用户角色列表
     */
    private List<RoleDTO> roleIds;
    
    /**
     * 用户权限列表
     */
    private List<PermissionDTO> permission;
    
    /**
     * 部门IDs
     */
    private String departmentIds;
}