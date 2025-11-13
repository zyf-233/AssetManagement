package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 资产领用审核列表查询请求参数对象
 * 对应前端审计列表查询接口参数
 */
@Data
public class ReceiveRecordAuditListReq {
    /**
     * 审核结果：1：通过；-1：驳回；0：查全部
     */
    private Integer auditResult;

    /**
     * 批量申请显示一条：1是
     */
    private Integer batchSingle;

    /**
     * 页
     */
    private Integer current;

    /**
     * 每页显示行数
     */
    private Integer limit;

    /**
     * 审批状态：0：待审批；1：已审批
     */
    private Integer status;

    /**
     * 用户id
     */
    private Integer userId;
}