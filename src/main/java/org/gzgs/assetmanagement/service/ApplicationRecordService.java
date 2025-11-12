package org.gzgs.assetmanagement.service;

import org.gzgs.assetmanagement.model.dto.AuditFlowDTO;
import org.gzgs.assetmanagement.model.dto.SysApplicationRecord;
import org.gzgs.assetmanagement.model.req.ApplicationRecordReq;
import org.gzgs.assetmanagement.model.req.AuditDataReq;
import org.gzgs.assetmanagement.model.req.BatchAuditReq;
import org.springframework.stereotype.Service;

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
     * @param jobNo         工单号
     * @param username      申请人姓名
     * @param assetName     资产名称
     * @param assetType     资产类别
     * @param status        状态
     * @param departmentId  部门
     * @param departmentIds 部门列表
     * @return 资产申请列表和总数
     */
    Map<String, Object> getApplicationRecordList(String jobNo, String username, String assetName,
                                                 Integer assetType, String status, Integer departmentId,
                                                 String departmentIds);

    /**
     * 根据ID查询申请资产详情
     *
     * @param id 资产申请记录ID
     * @return 资产详情
     */
    SysApplicationRecord getApplicationRecordById(String id);

    /**
     * 审核资产申请
     *
     * @param id           资产申请记录ID
     * @param auditDataReq 审核数据
     */
    void auditApplicationRecord(String id, AuditDataReq auditDataReq);

    /**
     * 获取资产申请审核列表
     *
     * @param type          审批类型：1：资产申请；3：资产领用；4：资产归还；5：资产核销
     * @param departmentIds 部门[部门和登录用户id二选一传参:登录接口返回的departmentIds]
     * @param userId        用户id[部门和登录用户id二选一传参:登录接口返回的id]
     * @param assetName     资产名称
     * @param jobNo         工单号
     * @return 资产申请审核列表和总数
     */
    Map<String, Object> getAuditList(Integer type, String departmentIds, Integer userId,
                                     String assetName, String jobNo);

    /**
     * 查询资产申请审批流列表
     *
     * @param id 资产申请记录ID
     * @return 审批流列表
     */
    List<AuditFlowDTO> getAuditFlowList(String id);

    /**
     * 批量审核资产申请
     *
     * @param batchAuditReq 批量审核数据
     */
    void batchAuditApplicationRecords(BatchAuditReq batchAuditReq);
}
