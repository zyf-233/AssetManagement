package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 审核资产申请请求参数对象
 * 用于封装审核资产申请操作的相关信息
 */
@Data
public class SysAuditLogReq {
    /**
     * 审核人员
     */
    private Integer auditBy;
    
    /**
     * 审核状态：1：通过；-1驳回
     */
    private Integer auditStatus;
    
    /**
     * 驳回原因
     */
    private String reason;
    
    /**
     * 下一个审批人ID（用于多级审批）
     */
    private Integer flowPath;
}