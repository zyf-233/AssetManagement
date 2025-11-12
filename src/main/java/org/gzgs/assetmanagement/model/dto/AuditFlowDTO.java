package org.gzgs.assetmanagement.model.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 审批流程数据传输对象
 * 用于在审批流程中传输用户相关信息
 */
@Data
public class AuditFlowDTO {
    /**
     * 用户ID
     */
    @TableId
    private Integer userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 职位
     */
    private String postName;

    /**
     * 审批状态：
     * -1：驳回
     *  1：通过
     *  null：暂未审批
     */
    private Integer auditStatus;

    /**
     * 驳回原由
     */
    private String reason;
}
