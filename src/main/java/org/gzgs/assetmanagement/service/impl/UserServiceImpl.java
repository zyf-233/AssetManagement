package org.gzgs.assetmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.config.BaseContext;
import org.gzgs.assetmanagement.model.dtos.*;
import org.gzgs.assetmanagement.model.entity.*;
import org.gzgs.assetmanagement.model.responses.LoginRes;
import org.gzgs.assetmanagement.model.requests.RegisterUserReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.mapper.*;
import org.gzgs.assetmanagement.service.UserService;
import org.gzgs.assetmanagement.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j // 启用 SLF4j 日志
@Service // 标记为 Spring 服务
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {

    private final UserRoleMapper userRoleMapper; // 用户角色关联 Mapper
    private final JwtUtil jwtUtil; // JWT 工具类
    private final RoleMapper roleMapper; // 角色 Mapper
    private final PermissionMapper permissionMapper; // 权限 Mapper
    private final RolePermissionMapper rolePermissionMapper; // 角色权限关联 Mapper
    private final DepartmentMapper departmentMapper; // 部门 Mapper
    private final UserMapper sysUserMapper;


    /**
     * 构造函数，注入所需的 Mapper 和工具类。
     *
     * @param userRoleMapper       用户角色关联 Mapper
     * @param jwtUtil              JWT 工具类
     * @param roleMapper           角色 Mapper
     * @param permissionMapper     权限 Mapper
     * @param rolePermissionMapper 角色权限关联 Mapper
     * @param departmentMapper     部门 Mapper
     */
    public UserServiceImpl(UserRoleMapper userRoleMapper, JwtUtil jwtUtil, RoleMapper roleMapper, PermissionMapper permissionMapper, RolePermissionMapper rolePermissionMapper, DepartmentMapper departmentMapper , UserMapper sysUserMapper) {
        this.userRoleMapper = userRoleMapper;
        this.jwtUtil = jwtUtil;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.departmentMapper = departmentMapper;
        this.sysUserMapper = sysUserMapper;
    }

    /**
     * 重置所有用户的密码为默认值。
     */
    @Override
    public void resetAllUserPasswords() {
        // 使用 Objects.requireNonNullElseGet 来处理 list() 可能返回 null 的情况
        List<SysUser> users = Objects.requireNonNullElseGet(this.list(), ArrayList::new);
        for (SysUser user : users) {
            // 使用 BCrypt 对密码进行哈希。默认密码是 "123456"。
            String hashedPassword = BCrypt.hashpw("123456", BCrypt.gensalt());
            user.setPassword(hashedPassword);
            // 更新用户密码
            this.updateById(user);
        }
        log.info("所有用户的密码已重置为默认密码。");
    }

    @Override
    public ResponseEntity<ResponseRes<Object>> getUserList(Integer page, Integer size, String keyword) {
        Page<SysUser> pageInfo = new Page<>(page != null ? page : 1, size != null ? size : 10);
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();

        // 如果提供了搜索关键字，则按用户名或昵称搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                    .like("username", keyword)
                    .or()
                    .like("nickname", keyword));
        }

        // 排除已删除用户
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");

        sysUserMapper.selectPage(pageInfo, queryWrapper);

        // 隐藏敏感信息
        pageInfo.getRecords().forEach(user -> {
            user.setPassword(null);
            user.setSalt(null);
        });

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageInfo.getRecords());
        result.put("total", pageInfo.getTotal());
        result.put("current", pageInfo.getCurrent());
        result.put("pages", pageInfo.getPages());

        return ResponseRes.success(result);
    }

    /**
     * 验证用户名和密码是否为空
     *
     * @param username 用户名
     * @param password 密码
     * @return 如果用户名或密码为空则返回错误响应，否则返回null
     */
    private ResponseEntity<ResponseRes<Object>> validateUsernameAndPassword(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return ResponseRes.error(HttpStatus.BAD_REQUEST.value(), "用户名或密码不能为空。");
        }
        return null;
    }

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return 如果用户名已存在则返回错误响应，否则返回null
     */
    private ResponseEntity<ResponseRes<Object>> checkIfUserExists(String username) {
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username); // WHERE username = ?
        SysUser existingUser = this.getOne(queryWrapper);
        if (existingUser != null) {
            return ResponseRes.error(HttpStatus.BAD_REQUEST.value(), "用户名已存在。");
        }
        return null;
    }

    /**
     * 认证用户登录。
     *
     * @param loginRequest 包含用户名和密码的登录请求。
     * @return 包含登录结果或错误信息的 ResponseEntity。
     */
    @Override
    public ResponseEntity<ResponseRes<Object>> authenticateUser(Map<String, String> loginRequest) {
        String username = loginRequest.get("certificate");
        String password = loginRequest.get("password");

        // 检查用户名和密码是否为空
        ResponseEntity<ResponseRes<Object>> validationResponse = validateUsernameAndPassword(username, password);
        if (validationResponse != null) {
            return validationResponse;
        }

        // 根据用户名查询用户信息
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username); // WHERE username = ?
        SysUser user = this.getOne(queryWrapper);

        // 检查用户是否存在
        if (user == null) {
            // 使用 HttpStatus.UNAUTHORIZED 表示 401 错误
            log.warn("登录尝试：用户不存在 - {}", username);
            return ResponseRes.error(HttpStatus.UNAUTHORIZED.value(), "用户不存在。");
        }

        // 验证密码是否正确
        if (!BCrypt.checkpw(password, user.getPassword())) {
            log.warn("登录尝试：密码错误 - 用户: {}", username);
            return ResponseRes.error(HttpStatus.UNAUTHORIZED.value(), "密码错误。");
        }
        log.info("用户 {} 登录成功。", username);

        // 获取用户角色 - 使用 MyBatis-Plus 条件构建器
        QueryWrapper<SysUserRole> userRoleQueryWrapper = new QueryWrapper<>();
        userRoleQueryWrapper.eq("user_id", user.getId()); // WHERE user_id = ?
        List<SysUserRole> userRoles = userRoleMapper.selectList(userRoleQueryWrapper);
        List<Integer> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId) // 提取角色 ID
                .filter(Objects::nonNull) // 过滤掉任何 null 的角色 ID
                .collect(Collectors.toList());

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), roleIds);
        log.info("生成 JWT Token：{}", token);

        // 构建返回数据
        LoginRes data = new LoginRes();
        data.setId(user.getId());
        data.setNickname(user.getNickname());
        data.setUsername(user.getUsername());
        data.setIcon(user.getIcon());
        data.setDepartmentId(user.getDepartmentId());

        // 查询部门信息
        String departmentName = "";
        String departmentIds = "";
        if (user.getDepartmentId() != null) {
            SysDepartment department = departmentMapper.selectById(user.getDepartmentId());
            if (department != null) {
                departmentName = department.getName() != null ? department.getName() : "";
                departmentIds = department.getSubIds() != null ? department.getSubIds() : "";
            }
        }

        data.setDepartmentName(departmentName);
        data.setToken(token);
        data.setDepartmentIds(departmentIds);

        // 查询用户角色信息
        if (!roleIds.isEmpty()) {
            QueryWrapper<SysRole> roleQueryWrapper = new QueryWrapper<>();
            roleQueryWrapper.in("id", roleIds); // WHERE id IN (...)
            List<SysRole> roles = roleMapper.selectList(roleQueryWrapper);

            List<RoleDTO> roleDTOs = roles.stream().map(role -> {
                RoleDTO roleDTO = new RoleDTO();
                // 确保安全地将 Long 转换为 Integer
                if (role.getId() != null) {
                    // 注意：如果 ID 非常大，Math.toIntExact 可能会导致溢出。
                    // 如果 Integer 类型的 ID 不需要支持超大值，则此转换是安全的。
                    roleDTO.setId(Math.toIntExact(role.getId()));
                }
                roleDTO.setName(role.getName());
                return roleDTO;
            }).collect(Collectors.toList());

            data.setRoleIds(roleDTOs);
        } else {
            data.setRoleIds(new ArrayList<>());
        }

        // 查询用户权限信息
        List<PermissionDTO> permissions = getUserPermissions(roleIds);
        data.setPermission(permissions);

        // 正确地返回 ResponseEntity<ResponseVO<Object>>
        return ResponseRes.success(data);
    }

    /**
     * 注册新用户。
     *
     * @param registerUserReq 包含注册信息的请求对象。
     * @return 包含注册结果或错误信息的 ResponseEntity。
     */
    @Override
    public ResponseEntity<ResponseRes<Object>> registerUser(RegisterUserReq registerUserReq) {
        String username = registerUserReq.getUsername();

        // 检查用户名是否为空
        if (username == null || username.isEmpty()) {
            return ResponseRes.error(HttpStatus.BAD_REQUEST.value(), "用户名不能为空。");
        }

        // 检查用户名是否已存在
        ResponseEntity<ResponseRes<Object>> userExistsResponse = checkIfUserExists(username);
        if (userExistsResponse != null) {
            return userExistsResponse;
        }

        // 创建新用户
        SysUser sysUser = new SysUser();
        sysUser.setUsername(registerUserReq.getUsername());
        sysUser.setNickname(registerUserReq.getNickname());
        sysUser.setDepartmentId(registerUserReq.getDepartmentId());
        sysUser.setIcon(registerUserReq.getIcon());
        sysUser.setTel(registerUserReq.getTel());
        sysUser.setPostId(registerUserReq.getPostId());
        
        // 设置默认密码
        String defaultPassword = "123456";
        String hashedPassword = BCrypt.hashpw(defaultPassword, BCrypt.gensalt());
        sysUser.setPassword(hashedPassword);
        
        // 考虑使用 java.time.LocalDateTime 来更好地处理日期时间
        sysUser.setCreateTime(System.currentTimeMillis());
        log.info("正在创建新用户: {}", sysUser.getUsername());

        // 将用户信息保存到数据库
        this.save(sysUser);

        // 为新用户分配角色
        if (registerUserReq.getRoleIds() != null && !registerUserReq.getRoleIds().isEmpty()) {
            for (Integer roleId : registerUserReq.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(sysUser.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        } else {
            // 如果没有指定角色，则分配默认角色 (角色 ID 为 11，表示部门资产管理员)
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(sysUser.getId());
            userRole.setRoleId(11); // 默认用户角色 ID
            userRoleMapper.insert(userRole);
        }

        // FIX: 如果需要，确保成功时的响应结构保持一致，但此处直接返回也是可以的。
        // 这是一个成功场景，返回 200 OK 和一个成功消息。
        return ResponseRes.success("用户添加成功。");
    }

    /**
     * 根据角色 ID 列表获取用户权限。
     *
     * @param roleIds 角色 ID 列表。
     * @return 权限 DTO 列表。
     */
    private List<PermissionDTO> getUserPermissions(List<Integer> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. 根据角色 ID 查询角色-权限关联信息
        QueryWrapper<SysRolePermission> rolePermissionQueryWrapper = new QueryWrapper<>();
        rolePermissionQueryWrapper.in("role_id", roleIds); // WHERE role_id IN (...)
        List<SysRolePermission> rolePermissions = rolePermissionMapper.selectList(rolePermissionQueryWrapper);

        // 2. 提取不重复的权限 ID
        List<Long> permissionIds = rolePermissions.stream()
                .map(SysRolePermission::getPermissionId) // 提取权限 ID
                .filter(Objects::nonNull) // 过滤掉任何 null 的权限 ID
                .distinct() // 去重
                .collect(Collectors.toList());

        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 3. 根据权限 ID 查询权限信息
        QueryWrapper<SysPermission> permissionQueryWrapper = new QueryWrapper<>();
        permissionQueryWrapper.in("id", permissionIds); // WHERE id IN (...)
        List<SysPermission> permissions = permissionMapper.selectList(permissionQueryWrapper);

        // 4. 构建权限树
        // 假设 0L 是根权限的父 ID
        return buildTree(permissions, 0L);
    }

    /**
     * 构建权限树。
     *
     * @param permissions 权限列表。
     * @param parentId    父权限 ID。
     * @return 权限树。
     */
    private List<PermissionDTO> buildTree(List<SysPermission> permissions, Long parentId) {
        List<PermissionDTO> tree = new ArrayList<>();

        // 过滤当前级别的权限
        List<SysPermission> currentLevel = permissions.stream()
                .filter(p -> Objects.equals(p.getPid(), parentId)) // 使用 Objects.equals 进行 null 安全的比较
                .toList();

        for (SysPermission permission : currentLevel) {
            PermissionDTO dto = new PermissionDTO();
            dto.setId(permission.getId());
            dto.setPid(permission.getPid());
            dto.setName(permission.getName());
            dto.setPath(permission.getPath());
            dto.setPermission(permission.getPermission());
            dto.setKeyword(permission.getKeyword());
            dto.setType(permission.getType());

            // 递归构建子权限
            List<PermissionDTO> children = buildTree(permissions, permission.getId());
            dto.setChildren(children); // 设置子节点，如果没有子节点则为空列表

            tree.add(dto);
        }

        return tree;
    }

    public ResponseEntity<ResponseRes<Object>> deleteUser(Integer id) {
        // 检查用户是否存在
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return ResponseRes.error("用户不存在");
        }

        // 执行删除操作（软删除）
        user.setDelFlag(1);
        user.setUpdateTime(System.currentTimeMillis());
        user.setUpdateBy(BaseContext.getCurrentId().toString()); // 获取当前操作用户
        sysUserMapper.updateById(user);

        return ResponseRes.success("用户删除成功");
    }

    public ResponseEntity<ResponseRes<Object>> getUserRoleNames(Integer userId) {
        // 检查用户是否存在
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getDelFlag() == 1) {
            return ResponseRes.error("用户不存在");
        }

        // 查询用户角色关联信息
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new QueryWrapper<SysUserRole>().eq("user_id", userId)
        );

        if (userRoles.isEmpty()) {
            return ResponseRes.success(new ArrayList<>());
        }

        // 提取角色ID列表
        List<Integer> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        // 查询角色详细信息
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);

        // 过滤已删除的角色并提取角色名称
        List<String> roleNames = roles.stream()
                .filter(role -> role.getDelFlag() == 0)
                .map(SysRole::getName)
                .collect(Collectors.toList());

        return ResponseRes.success(roleNames);
    }


}
