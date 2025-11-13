package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

import java.util.List;

/**
 * 批量审核请求参数对象
 * 用于封装批量审核操作的相关信息
 */
@Data
public class BatchAuditReq {
    /**
     * 资产申请记录ID列表
     */
    private List<String> ids;

    /**
     * 审核状态：1 - 通过, -1 - 驳回
     */
    private Integer auditStatus;

    /**
     * 驳回原因
     */
    private String reason;
}
