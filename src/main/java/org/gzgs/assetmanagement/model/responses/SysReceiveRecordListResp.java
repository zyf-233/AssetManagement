package org.gzgs.assetmanagement.model.responses;

import lombok.Data;
import org.gzgs.assetmanagement.model.entity.SysAuditLog;

import java.util.List;

/**
 * 资产领用详情响应对象
 */
@Data
public class SysReceiveRecordListResp {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 工单号
     */
    private String jobNo;

    /**
     * 申请人id
     */
    private Integer userId;

    /**
     * 申请人姓名
     */
    private String username;

    /**
     * 部门id
     */
    private Integer departmentId;

    /**
     * 部门
     */
    private String departmentName;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产类别Id
     */
    private Integer assetType;

    /**
     * 资产类别
     */
    private String assetTypeName;

    /**
     * 资产编号
     */
    private String assetCode;

    /**
     * 数量
     */
    private Integer num;

    /**
     * 单位
     */
    private String units;

    /**
     * 具体描述
     */
    private String description;

    /**
     * 审批流程
     */
    private Integer flowPath;

    /**
     * 状态0：待审核；1：通过；-1：驳回；2：主动撤销；3：已领用；4：归还中；5：已归还
     */
    private Integer status;

    /**
     * 状态文字
     */
    private String statusText;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 修改时间
     */
    private Long updateTime;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 使用姓名
     */
    private String usedBy;

    /**
     * 审批流程日志
     */
    private List<SysAuditLog> sysAuditLogs;
}