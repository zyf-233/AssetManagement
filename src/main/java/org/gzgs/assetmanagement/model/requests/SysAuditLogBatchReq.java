package org.gzgs.assetmanagement.model.requests;

import lombok.Data;
import java.util.List;

@Data
public class SysAuditLogBatchReq {
    
    /**
     * 审批状态：1：通过；-1驳回
     */
    private Integer auditStatus;
    
    /**
     * 申请审批列表id集合
     */
    private List<Integer> idList;
}