package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 系统角色实体类
 * 对应数据库中的角色表
 */
@Data
public class SysRole {
    /**
     * 角色ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 角色名称
     */
    private String name;
    
    /**
     * 角色描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private Long createTime;
    
    /**
     * 创建者
     */
    private String createBy;
    
    /**
     * 更新时间
     */
    private Long updateTime;
    
    /**
     * 更新者
     */
    private String updateBy;
    
    /**
     * 删除标识: 0 -> 正常, 1 -> 已删除
     */
    private Integer delFlag;

}
