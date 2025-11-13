package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 资产申请表
 * 对应数据库中的sys_application_record表
 */
@Data
public class SysApplicationRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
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
     * 申请部门/申请单位id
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
     * 单位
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
     * 审批流程；-1：处理完毕，无需提交上级处理；正常情况为当前审批用户id
     */
    private Integer flowPath;

    /**
     * 状态：0：待审批；1：通过；-1：驳回；2：主动撤销；-2：审批中
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 更新时间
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
}