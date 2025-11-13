package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 采购记录列表查询请求参数对象
 * 对应前端分页查询接口参数
 */
@Data
public class PurchaseRecordListReq {
    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 页
     */
    private Integer current;

    /**
     * 每页显示行数
     */
    private Integer limit;

    /**
     * 采购状态：0-采购中；1-采购完成已入库
     */
    private Integer purchaseStatus;
}