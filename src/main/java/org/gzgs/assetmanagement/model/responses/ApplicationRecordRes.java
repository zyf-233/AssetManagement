package org.gzgs.assetmanagement.model.responses;

import lombok.Data;
import org.gzgs.assetmanagement.model.entity.SysAuditLog;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资产申请详情响应对象
 */
@Data
public class ApplicationRecordRes {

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
     * 资产申请部门
     */
    private String departmentName;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产类别
     */
    private Integer assetType;

    /**
     * 资产类别名称
     */
    private String assetTypeName;

    /**
     * 数量
     */
    private Integer num;

    /**
     * 单位：千克、页、米
     */
    private String units;

    /**
     * 预算单价
     */
    private BigDecimal budgetPrice;

    /**
     * 具体描述
     */
    private String description;

    /**
     * 审批流程，当前资产申请的审批人员
     */
    private Integer flowPath;

    /**
     * 状态: 0：审批中；1：通过；-1：驳回；2：主动撤销；-2：审批中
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
     * 规格/型号
     */
    private String specification;

    /**
     * 关联job_no，批量上传字段
     */
    private String relateJobNo;

    /**
     * 总价
     */
    private BigDecimal totalPrice;

    /**
     * 审批日志
     */
    private List<SysAuditLog> sysAuditLogs;
}