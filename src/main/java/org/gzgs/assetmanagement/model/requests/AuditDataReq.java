package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 审核数据请求参数对象
 * 用于封装审核操作的相关信息
 */
@Data
public class AuditDataReq {

    /**
     * 审核类型 (例如：1-资产申请, 2-资产领用等)
     */
    private Integer type;

    /**
     * 关联数据的ID (例如：申请记录ID, 领用单ID等)
     */
    private String relatedId;

    /**
     * 审核人ID
     */
    private String auditBy;

    /**
     * 审核人姓名
     */
    private String auditName;

    /**
     * 审核状态 (例如：0-待审核, 1-通过, 2-驳回)
     */
    private Integer auditStatus;

    /**
     * 审核意见/原因
     */
    private String reason;
}
