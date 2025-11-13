package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 资产领用记录请求参数对象
 * 用于封装用户提交的资产领用信息
 */
@Data
public class SysReceiveRecordReq {
    /**
     * 资产编号
     */
    private String assetCode;

    /**
     * 具体描述
     */
    private String description;

    /**
     * 数量
     */
    private Integer num;

    /**
     * 使用人姓名
     */
    private String usedBy;

    /**
     * 系统用户id-->领用人id
     */
    private Integer userId;
    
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
     * 单位
     */
    private String units;
    
    /**
     * 规格/型号
     */
    private String specification;
}