package org.gzgs.assetmanagement.service;

import org.gzgs.assetmanagement.model.entity.SysReceiveRecord;
import org.gzgs.assetmanagement.model.requests.*;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.gzgs.assetmanagement.model.responses.SysReceiveRecordListResp;

import java.util.List;
import java.util.Map;

public interface ReceiveRecordService {

    /**
     * 处理资产领用记录
     *
     * @param receiveRecordReq 资产领用记录数据传输对象
     */
    void processAssetReceiveRecord(SysReceiveRecordReq receiveRecordReq);

    /**
     * 获取资产领用记录列表
     *
     * @param req 查询条件
     * @return 分页结果
     */
    Map<String, Object> getReceiveRecordList(ReceiveRecordListReq req);

    /**
     * 获取资产领用审核列表
     *
     * @param req 查询条件
     * @return 分页结果
     */
    Map<String, Object> getReceiveRecordAuditList(ReceiveRecordAuditListReq req);

    /**
     * 根据ID获取资产领用详情
     *
     * @param id 资产领用记录ID
     * @return 资产领用详情
     */
    SysReceiveRecordListResp getReceiveRecordDetailWithLogs(Long id);

    /**
     * 撤回资产申请
     *
     * @param id 资产领用记录ID
     */
    void recallReceiveRecord(Long id);

    /**
     * 确认领用
     *
     * @param id 资产领用记录ID
     */
    void confirmReceive(Long id);

    /**
     * 审核资产领用
     *
     * @param id          资产领用记录ID
     * @param auditLogReq 审核信息
     */
    void auditReceiveRecord(Long id, SysAuditLogReq auditLogReq);
    
    /**
     * 批量审核资产领用
     *
     * @param batchAuditReq 批量审核信息
     */
    void batchAuditReceiveRecords(SysAuditLogBatchReq batchAuditReq);
    
    /**
     * 查询资产领用审批流列表
     *
     * @param id 资产领用记录ID
     * @return 审批流列表
     */
    List<FlowPathRes> getReceiveRecordAuditFlow(Long id);
}