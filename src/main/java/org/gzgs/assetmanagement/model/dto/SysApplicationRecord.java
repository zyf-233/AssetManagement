package org.gzgs.assetmanagement.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 申请记录实体类
 * 对应数据库中的申请记录表
 */
@Data
public class SysApplicationRecord {
    /**
     * 主键
     */
    @TableId
    private Integer id;

    /**
     * 工单号
     */
    @TableField("job_no")
    private String jobNo;

    /**
     * 申请人ID
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 申请人姓名
     */
    private String username;

    /**
     * 部门ID
     */
    @TableField("department_id")
    private Integer departmentId;

    /**
     * 资产名称
     */
    @TableField("asset_name")
    private String assetName;

    /**
     * 资产类别
     */
    @TableField("asset_type")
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
    @TableField("budget_price")
    private Double budgetPrice;

    /**
     * 具体描述
     */
    private String description;

    /**
     * 审批流程
     */
    @TableField("flow_path")
    private Integer flowPath;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private String updateTime;

    /**
     * 规格/型号
     */
    private String specification;

    /**
     * 关联工单号
     */
    @TableField("relate_job_no")
    private String relateJobNo;
}
