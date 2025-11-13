package org.gzgs.assetmanagement.model.dtos;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 角色数据传输对象
 * 用于在不同层之间传输角色信息
 */
@Data
public class RoleDTO {
    /**
     * 角色唯一标识符
     */
    @TableId
    private Integer id;

    /**
     * 角色名称
     */
    private String name;
}
