package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 角色权限关联实体类
 * 用于建立角色与权限之间的多对多关系
 */
@Data
public class SysRolePermission {
    /**
     * 角色ID
     */
    @TableId(type = IdType.INPUT)
    private Long roleId;
    
    /**
     * 权限ID
     */
    private Long permissionId;
}
