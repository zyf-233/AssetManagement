package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 系统权限实体类
 * 对应数据库中的权限表
 */
@Data
public class SysPermission {
    /**
     * 权限ID
     */
    @TableId(type = IdType.AUTO)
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
     * 图标
     */
    private String icon;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 关键字
     */
    private String keyword;
    
    /**
     * 权限标识
     */
    private String permission;
    
    /**
     * 权限类型
     */
    private Integer type;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private Long createTime;
    
    /**
     * 创建者
     */
    private Long createBy;
    
    /**
     * 删除标识: 0 -> 正常, 1 -> 已删除
     */
    private Integer delFlag;

}
