package org.gzgs.assetmanagement.model.dtos;

import lombok.Data;
import java.util.List;

/**
 * 权限数据传输对象
 * 用于在不同层之间传输权限信息
 */
@Data
public class PermissionDTO {
    /**
     * 权限ID
     */
    private Long id;
    
    /**
     * 父级权限ID
     */
    private Long pid;
    
    /**
     * 权限名称
     */
    private String name;
    
    /**
     * 权限路径
     */
    private String path;
    
    /**
     * 权限标识
     */
    private String permission;
    
    /**
     * 权限关键字
     */
    private String keyword;
    
    /**
     * 子权限列表
     */
    private List<PermissionDTO> children;
    
    /**
     * 权限类型
     */
    private Integer type;

}
