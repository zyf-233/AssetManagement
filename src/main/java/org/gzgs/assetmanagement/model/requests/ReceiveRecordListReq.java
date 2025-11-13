package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 资产领用记录列表查询请求参数对象
 * 对应前端分页查询接口参数
 */
@Data
public class ReceiveRecordListReq {
    /**
     * 资产编号
     */
    private String assetCode;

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
     * 状态：0：待审批；1：通过；-1：驳回；2：主动撤销；3：已领用；4：归还中；5：已归还
     */
    private Integer status;
}