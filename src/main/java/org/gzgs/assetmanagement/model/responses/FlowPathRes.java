package org.gzgs.assetmanagement.model.responses;

import lombok.Data;

/**
 * 审批返回体
 * FlowPathResp
 */
@Data
public class FlowPathRes {
    /**
     * 审批状态：-1：驳回；1：通过；null：暂未审批
     */
    private Integer auditStatus;

    /**
     * 职位
     */
    private String postName;

    /**
     * 驳回原由
     */
    private String reason;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户名
     */
    private String username;
}