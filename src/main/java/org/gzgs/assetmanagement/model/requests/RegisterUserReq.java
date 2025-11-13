package org.gzgs.assetmanagement.model.requests;

import lombok.Data;

import java.util.List;

/**
 * 添加用户请求参数对象
 * 用于封装添加用户时提交的信息
 */
@Data
public class RegisterUserReq {

    /**
     * 部门ID
     */
    private Integer departmentId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像
     */
    private String icon;

    /**
     * 角色ID列表
     */
    private List<Integer> roleIds;

    /**
     * 电话号码
     */
    private String tel;

    /**
     * 岗位ID
     */
    private String postId;
}