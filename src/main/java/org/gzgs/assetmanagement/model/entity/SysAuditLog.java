package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 系统审计日志实体类
 * 用于记录系统中的各种审计操作
 */
@Data
public class SysAuditLog {
    /**
     * 主键ID
     */
    @TableId
    private Integer id;
    
    /**
     * 日志类型
     */
    private Integer type;
    
    /**
     * 关联ID
     */
    private Long relatedId;
    
    /**
     * 审批人ID
     */
    private Integer auditBy;
    
    /**
     * 审批人姓名
     */
    private String auditName;
    
    /**
     * 审批状态
     */
    private Integer auditStatus;
    
    /**
     * 驳回原因
     */
    private String reason;
    
    /**
     * 审批时间
     */
    private Long auditTime;
}
