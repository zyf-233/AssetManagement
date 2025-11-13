package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 采购确认请求类
 */
@Data
public class SysPurchaseConfirmReq {
    
    /**
     * 实际资产名称
     */
    private String actualAssetName;
    
    /**
     * 实际资产类别
     */
    private Integer actualAssetType;
    
    /**
     * 实际数量
     */
    private Integer actualNum;
    
    /**
     * 实际单价
     */
    private java.math.BigDecimal actualPrice;
    
    /**
     * 实际规格型号
     */
    private String actualSpecification;
    
    /**
     * 实际采购总金额
     */
    private java.math.BigDecimal actualTotalMount;
    
    /**
     * 实际单位，m、kg
     */
    private String actualUnits;
    
    /**
     * 采购描述
     */
    private String buyDescription;
    
    /**
     * 确认采购入库用户id
     */
    private Integer confirmUserId;
    
    /**
     * 采购完成日期
     */
    private Long purchaseTime;
}