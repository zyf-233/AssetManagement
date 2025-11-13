package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 采购记录实体类
 */
@Data
@TableName("sys_purchase_record")
public class SysPurchaseRecord {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 资产编码
     */
    private String assetCode;
    
    /**
     * 工单号
     */
    private String jobNo;
    
    /**
     * 采购人ID
     */
    private Integer buyer;
    
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 用户名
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
     * 资产类型
     */
    private Integer assetType;
    
    /**
     * 预算数量
     */
    private Integer budgetNum;
    
    /**
     * 预算单价
     */
    private java.math.BigDecimal budgetPrice;
    
    /**
     * 实际数量
     */
    private Integer actualNum;
    
    /**
     * 实际单价
     */
    private java.math.BigDecimal actualPrice;
    
    /**
     * 单位
     */
    private String units;
    
    /**
     * 实际单位
     */
    private String actualUnits;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 采购状态：0-采购中；1-采购完成已入库
     */
    private Integer purchaseStatus;
    
    /**
     * 创建时间（时间戳）
     */
    private Long createTime;
    
    /**
     * 采购时间（时间戳）
     */
    private Long purchaseTime;
    
    /**
     * 更新时间（时间戳）
     */
    private Long updateTime;
    
    /**
     * 规格型号
     */
    private String specification;
    
    /**
     * 采购人姓名
     */
    private String buyerName;
    
    /**
     * 实际总价
     */
    private java.math.BigDecimal actualTotalMount;
    
    /**
     * 采购描述
     */
    private String buyDescription;
    
    /**
     * 实际资产名称
     */
    private String actualAssetName;
    
    /**
     * 实际资产类型
     */
    private Integer actualAssetType;
}