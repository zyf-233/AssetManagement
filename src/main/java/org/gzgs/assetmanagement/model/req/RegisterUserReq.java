package org.gzgs.assetmanagement.model.req;

import lombok.Data;

/**
 * 用户注册请求参数对象
 * 用于封装用户注册时提交的用户名和密码信息
 */
@Data
public class RegisterUserReq {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

}
