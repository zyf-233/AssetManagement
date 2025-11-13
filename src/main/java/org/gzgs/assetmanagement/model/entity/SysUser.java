package org.gzgs.assetmanagement.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 系统用户信息
 * 对应数据库中的用户表
 */
@Data
public class SysUser {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 部门ID
     */
    private Integer departmentId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String tel;

    /**
     * 头像URL
     */
    private String icon;

    /**
     * 密码 (通常是加密后的)
     */
    private String password;

    /**
     * 加密使用的盐
     */
    private String salt;

    /**
     * 岗位ID
     */
    private String postId;

    /**
     * 上级岗位ID
     */
    private String superiorPostId;

    /**
     * 创建时间 (时间戳)
     */
    private Long createTime;

    /**
     * 创建者 (用户名或ID)
     */
    private String createBy;

    /**
     * 更新时间 (时间戳)
     */
    private Long updateTime;

    /**
     * 更新者 (用户名或ID)
     */
    private String updateBy;

    /**
     * 小程序OpenID
     */
    private String openid;

    /**
     * 删除标识: 0 -> 正常, 1 -> 已删除
     */
    private Integer delFlag;
}
