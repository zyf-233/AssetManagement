package org.gzgs.assetmanagement.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.gzgs.assetmanagement.model.entity.SysUser;
import org.gzgs.assetmanagement.model.requests.RegisterUserReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface UserService extends IService<SysUser> {
    // 重置所有用户密码
    void resetAllUserPasswords();

    // 登录
    ResponseEntity<ResponseRes<Object>> authenticateUser(Map<String, String> loginRequest);

    // 注册
    ResponseEntity<ResponseRes<Object>> registerUser(RegisterUserReq registerUserReq);

    ResponseEntity<ResponseRes<Object>> getUserList(Integer page, Integer size, String keyword);

    ResponseEntity<ResponseRes<Object>> deleteUser(Integer id);

    ResponseEntity<ResponseRes<Object>> getUserRoleNames(Integer id);
}
