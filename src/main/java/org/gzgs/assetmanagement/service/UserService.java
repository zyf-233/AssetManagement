package org.gzgs.assetmanagement.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.gzgs.assetmanagement.model.dto.SysUser;
import org.gzgs.assetmanagement.model.req.RegisterUserReq;
import org.gzgs.assetmanagement.model.vo.ResponseVO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface UserService extends IService<SysUser> {
    // 重置所有用户密码
    void resetAllUserPasswords();

    // 登录
    ResponseEntity<ResponseVO<Object>> authenticateUser(Map<String, String> loginRequest);

    // 注册
    ResponseEntity<ResponseVO<Object>> registerUser(RegisterUserReq registerUserReq);
}
