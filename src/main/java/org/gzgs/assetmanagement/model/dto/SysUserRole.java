package org.gzgs.assetmanagement.model.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 用户角色关联实体类
 * 用于建立用户与角色之间的多对多关系
 */
@Data
public class SysUserRole {
    /**
     * 主键id
     */
    @TableId
    private Integer id;
    
    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 角色id
     */
    private Integer roleId;

}
