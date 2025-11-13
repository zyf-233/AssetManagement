package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 系统部门实体类
 * 对应数据库中的部门表
 */
@Data
public class SysDepartment {
    /**
     * 部门ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 父级部门ID
     */
    private Long pid;
    
    /**
     * 部门名称
     */
    private String name;
    
    /**
     * 部门描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private Long createTime;
    
    /**
     * 创建者
     */
    private Long createBy;
    
    /**
     * 更新时间
     */
    private Long updateTime;
    
    /**
     * 更新者
     */
    private Long updateBy;
    
    /**
     * 删除标识: 0 -> 正常, 1 -> 已删除
     */
    private Integer delFlag;
    
    /**
     * 子部门IDs
     */
    private String subIds;

}
