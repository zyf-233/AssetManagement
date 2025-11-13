package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 资产领用记录
 * 对应数据库中的sys_receive_record表
 */
@Data
public class SysReceiveRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单号（与归还关联）
     */
    private String jobNo;

    /**
     * 领用人id
     */
    private Integer userId;

    /**
     * 领用人姓名
     */
    private String username;

    /**
     * 领用部门/公司id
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
     * 审批人员id；-1：审批流程结束
     */
    private Integer flowPath;

    /**
     * 0：默认；1：通过；-1：驳回；2：主动撤销；3：已领用；4：归还中；5：已归还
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
     * 使用人员的姓名
     */
    private String usedBy;
}