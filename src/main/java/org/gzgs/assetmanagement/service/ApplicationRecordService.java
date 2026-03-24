package org.gzgs.assetmanagement.service;

import org.gzgs.assetmanagement.model.requests.*;
import org.gzgs.assetmanagement.model.responses.ApplicationRecordRes;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public interface ApplicationRecordService {

    /**
     * 处理资产申请记录
     *
     * @param applicationRecordReq 资产申请记录数据传输对象
     */
    void processAssetApplicationRecord(ApplicationRecordReq applicationRecordReq);

    /**
     * 获取资产申请列表
     *
     * @param req 查询条件
     * @return 资产申请列表和总数
     */
    Map<String, Object> getApplicationRecordList(ApplicationRecordListReq req);

    /**
     * 根据ID查询申请资产完整详情（包含审批日志）
     *
     * @param id 资产申请记录ID
     * @return 资产完整详情
     */
    ApplicationRecordRes getApplicationRecordDetailWithLogs(String id);

    /**
     * 更新资产申请记录
     *
     * @param id 资产申请记录ID
     * @param applicationRecordReq 更新的资产申请信息
     */
    void updateApplicationRecord(String id, ApplicationRecordReq applicationRecordReq);

    /**
     * 获取资产申请审核列表
     *
     * @param req 查询条件
     * @return 资产申请审核列表和总数
     */
    Map<String, Object> getAuditList(AuditListReq req);
    
    /**
     * 撤销资产申请
     * 
     * @param id 资产申请记录ID
     */
    void undoApplicationRecord(String id);
    
    /**
     * 审核资产申请
     * 
     * @param id 资产申请记录ID
     * @param auditReq 审核请求参数
     */
    void auditApplicationRecord(String id, SysAuditLogReq auditReq);
    
    /**
     * 批量审核资产申请
     *
     * @param batchReq 批量审核请求参数
     */
    void batchAuditApplicationRecord(SysAuditLogBatchReq batchReq);
    
    /**
     * 查询资产申请审批流列表
     *
     * @param id 资产申请记录ID
     * @return 审批流列表
     */
    List<FlowPathRes> getAuditFlowList(String id);

    List<ApplicationRecordRes> getApplicationRecordsByRelateJobNo(String relateJobNo);
}