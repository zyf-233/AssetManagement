package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

/**
 * 资产申请列表查询请求参数对象
 * 对应前端分页查询接口参数
 */
@Data
public class ApplicationRecordListReq {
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
     * 部门
     */
    private String departmentId;

    /**
     * 部门[必传参:登录接口返回的departmentIds]
     */
    private String departmentIds;

    /**
     * 状态-->0：待审批；1：通过；-1：驳回；2：主动撤销；-2：审批中
     */
    private Integer status;
}