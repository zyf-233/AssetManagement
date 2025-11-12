package org.gzgs.assetmanagement.model.req;

import lombok.Data;

/**
 * 资产申请记录请求参数对象
 * 用于封装用户提交的资产申请信息
 */
@Data
public class ApplicationRecordReq {
    /**
     * 申请人ID
     */
    private Integer userId;

    /**
     * 申请人姓名
     */
    private String username;

    /**
     * 部门ID
     */
    private Integer departmentId;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产类别
     */
    private Integer assetType;

    /**
     * 数量
     */
    private Integer num;

    /**
     * 单位 (例如：m, kg)
     */
    private String units;

    /**
     * 预算单价
     */
    private Double budgetPrice;

    /**
     * 具体描述
     */
    private String description;

    /**
     * 审批流程
     */
    private Integer flowPath;

    /**
     * 规格/型号
     */
    private String specification;

    /**
     * 关联的工单号，用于批量上传场景
     */
    private String relateJobNo;
}
