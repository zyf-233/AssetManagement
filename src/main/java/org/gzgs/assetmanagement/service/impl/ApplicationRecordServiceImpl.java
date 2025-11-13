package org.gzgs.assetmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.model.dtos.AuditFlowDTO;
import org.gzgs.assetmanagement.model.entity.SysApplicationRecord;
import org.gzgs.assetmanagement.model.entity.SysAuditLog;
import org.gzgs.assetmanagement.model.entity.SysUser;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordListReq;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordReq;
import org.gzgs.assetmanagement.model.requests.AuditDataReq;
import org.gzgs.assetmanagement.model.requests.BatchAuditReq;
import org.gzgs.assetmanagement.mapper.ApplicationRecordMapper;
import org.gzgs.assetmanagement.mapper.AuditLogMapper;
import org.gzgs.assetmanagement.mapper.UserMapper;
import org.gzgs.assetmanagement.service.ApplicationRecordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Slf4j
@Service
public class ApplicationRecordServiceImpl implements ApplicationRecordService {

    private final UserMapper userMapper; // 用户信息
    private final ApplicationRecordMapper applicationRecordMapper; // 资产申请记录
    private final AuditLogMapper auditLogMapper; // 审核日志

    /**
     * 构造函数，注入依赖
     *
     * @param userMapper              用户信息
     * @param applicationRecordMapper 资产申请记录
     * @param auditLogMapper          审核日志
     */
    private ApplicationRecordServiceImpl(UserMapper userMapper, ApplicationRecordMapper applicationRecordMapper, AuditLogMapper auditLogMapper) {
        this.userMapper = userMapper;
        this.applicationRecordMapper = applicationRecordMapper;
        this.auditLogMapper = auditLogMapper;
    }

    @Override
    public void processAssetApplicationRecord(ApplicationRecordReq applicationRecordReq) {
        // 传入的参数
        log.info("资产申请记录: {}", applicationRecordReq.toString());
        // 1. 验证数据有效性
        validateApplicationRecord(applicationRecordReq);

        // 2. 保存到数据库
        saveApplicationRecord(applicationRecordReq);

        // 3. 发送通知等（这里只是打印日志，实际项目中可能需要发送邮件或消息通知）
        log.info("资产申请创建成功，申请单号: {}", generateJobNo());
    }

    @Override
    public Map<String, Object> getApplicationRecordList(ApplicationRecordListReq req) {
        // 构建查询条件
        QueryWrapper<SysApplicationRecord> queryWrapper = new QueryWrapper<>();

        // 添加查询条件
        if (StringUtils.hasText(req.getAssetName())) {
            queryWrapper.like("asset_name", req.getAssetName());
        }

        if (req.getStatus() != null) {
            queryWrapper.eq("status", req.getStatus());
        }

        if (StringUtils.hasText(req.getDepartmentId())) {
            queryWrapper.eq("department_id", req.getDepartmentId());
        }

        // 处理部门ID列表
        if (StringUtils.hasText(req.getDepartmentIds())) {
            List<String> deptIdList = Arrays.asList(req.getDepartmentIds().split(","));
            queryWrapper.in("department_id", deptIdList);
        }

        // 处理分页
        int current = req.getCurrent() != null ? req.getCurrent() : 1;
        int size = req.getLimit() != null ? req.getLimit() : 10;

        // 执行分页查询
        IPage<SysApplicationRecord> page = new Page<>(current, size);
        IPage<SysApplicationRecord> resultPage = applicationRecordMapper.selectPage(page, queryWrapper);

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", resultPage.getRecords());
        resultMap.put("total", resultPage.getTotal());

        return resultMap;
    }

    @Override
    public SysApplicationRecord getApplicationRecordById(String id) {
        return applicationRecordMapper.selectById(id);
    }

    @Override
    public void auditApplicationRecord(String id, AuditDataReq auditDataReq) {
        // 1. 查询记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }

        // 2. 更新记录状态
        record.setStatus(auditDataReq.getAuditStatus());
        applicationRecordMapper.updateById(record);

        // 3. 保存审核日志到数据库
        SysAuditLog auditLog = new SysAuditLog();
        auditLog.setType(auditDataReq.getType());
        auditLog.setRelatedId(Long.valueOf(auditDataReq.getRelatedId()));
        auditLog.setAuditBy(Integer.valueOf(auditDataReq.getAuditBy()));
        auditLog.setAuditName(auditDataReq.getAuditName());
        auditLog.setAuditStatus(auditDataReq.getAuditStatus());
        auditLog.setReason(auditDataReq.getReason());
        auditLog.setAuditTime(System.currentTimeMillis());
        auditLogMapper.insert(auditLog);

        // 4. 记录审核日志（示例，实际项目中可能需要更复杂的逻辑）
        log.info("审核记录: ID={}, 审核人={}, 状态={}, 原因={}",
                id, auditDataReq.getAuditName(), auditDataReq.getAuditStatus(), auditDataReq.getReason());
    }

    @Override
    public List<AuditFlowDTO> getAuditFlowList(String id) {
        // 根据资产申请记录ID查询相关的审批日志
        QueryWrapper<SysAuditLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("related_id", id);
        queryWrapper.orderByAsc("audit_time"); // 按审批时间升序排序

        List<SysAuditLog> auditLogs = auditLogMapper.selectList(queryWrapper);
        List<AuditFlowDTO> auditFlowList = new ArrayList<>();

        // 转换为AuditFlowDTO
        for (SysAuditLog auditLog : auditLogs) {
            AuditFlowDTO auditFlowRes = new AuditFlowDTO();
            auditFlowRes.setUserId(auditLog.getAuditBy());
            auditFlowRes.setUsername(auditLog.getAuditName());
            // 简化处理，实际项目中可能需要根据postId查询具体职位名称
            auditFlowRes.setPostName("审批人");
            auditFlowRes.setAuditStatus(auditLog.getAuditStatus());
            auditFlowRes.setReason(auditLog.getReason());

            auditFlowList.add(auditFlowRes);
        }

        return auditFlowList;
    }

    @Override
    public void batchAuditApplicationRecords(BatchAuditReq batchAuditReq) {
        List<String> ids = batchAuditReq.getIds();
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("资产申请记录ID列表不能为空");
        }

        Integer auditStatus = batchAuditReq.getAuditStatus();
        if (auditStatus == null) {
            throw new IllegalArgumentException("审核状态不能为空");
        }

        // 批量更新资产申请记录状态
        for (String id : ids) {
            // 1. 查询记录
            SysApplicationRecord record = applicationRecordMapper.selectById(id);
            if (record == null) {
                log.warn("记录不存在，ID: {}", id);
                continue;
            }

            // 2. 更新记录状态
            record.setStatus(auditStatus);
            applicationRecordMapper.updateById(record);

            // 3. 保存审核日志到数据库
            SysAuditLog auditLog = new SysAuditLog();
            auditLog.setType(1); // 资产申请类型
            auditLog.setRelatedId(Long.valueOf(id));
            auditLog.setAuditBy(1); // 默认审核人ID，实际项目中应该从上下文获取
            auditLog.setAuditName("系统批量审核"); // 默认审核人姓名
            auditLog.setAuditStatus(auditStatus);
            auditLog.setReason(batchAuditReq.getReason());
            auditLog.setAuditTime(System.currentTimeMillis());
            auditLogMapper.insert(auditLog);
        }
    }

    @Override
    public Map<String, Object> getAuditList(Integer type, String departmentIds, Integer userId,
                                            String assetName, String jobNo) {
        // 构建查询条件
        QueryWrapper<SysApplicationRecord> queryWrapper = new QueryWrapper<>();

        // 根据审批类型筛选（通过关联的审批日志）
        if (type != null) {
            // 需要关联查询审批日志表，找出对应类型的申请记录
            queryWrapper.eq("flow_path", type);
        }

        // 根据部门筛选
        if (StringUtils.hasText(departmentIds)) {
            List<String> deptIdList = Arrays.asList(departmentIds.split(","));
            queryWrapper.in("department_id", deptIdList);
        } else if (userId != null) {
            // 如果没有传部门，但传了用户ID，则根据用户所在部门筛选
            SysUser user = userMapper.selectById(userId);
            if (user != null) {
                queryWrapper.eq("department_id", user.getDepartmentId());
            }
        }

        // 根据资产名称筛选
        if (StringUtils.hasText(assetName)) {
            queryWrapper.like("asset_name", assetName);
        }

        // 根据工单号筛选
        if (StringUtils.hasText(jobNo)) {
            queryWrapper.eq("job_no", jobNo);
        }

        // 只查询待审批状态的记录
        queryWrapper.eq("status", "0");

        // 执行查询
        List<SysApplicationRecord> records = applicationRecordMapper.selectList(queryWrapper);
        int total = records.size();

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", total);

        return resultMap;
    }

    /**
     * 验证资产申请记录数据的有效性
     *
     * @param applicationRecordReq 资产申请记录
     */
    private void validateApplicationRecord(ApplicationRecordReq applicationRecordReq) {
        // 验证申请人ID
        if (applicationRecordReq.getUserId() == null) {
            throw new IllegalArgumentException("申请人ID不能为空");
        }

        // 验证申请人是否存在
        SysUser user = userMapper.selectById(applicationRecordReq.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("指定的申请人不存在");
        }

        // 验证部门ID
        if (applicationRecordReq.getDepartmentId() == null) {
            throw new IllegalArgumentException("部门ID不能为空");
        }

        // 验证资产名称
        if (!StringUtils.hasText(applicationRecordReq.getAssetName())) {
            throw new IllegalArgumentException("资产名称不能为空");
        }

        // 验证资产类别
        if (applicationRecordReq.getAssetType() == null) {
            throw new IllegalArgumentException("资产类别不能为空");
        }

        // 验证数量
        if (applicationRecordReq.getNum() == null || applicationRecordReq.getNum() <= 0) {
            throw new IllegalArgumentException("资产数量必须大于0");
        }

        // 验证预算单价（可选字段，但如果提供则必须大于0）
        if (applicationRecordReq.getBudgetPrice() != null && applicationRecordReq.getBudgetPrice() <= 0) {
            throw new IllegalArgumentException("预算单价必须大于0");
        }
    }

    /**
     * 保存资产申请记录到数据库
     *
     * @param applicationRecordReq 资产申请记录
     */
    private void saveApplicationRecord(ApplicationRecordReq applicationRecordReq) {
        SysApplicationRecord recordDTO = new SysApplicationRecord();
        // 手动映射字段，处理名称不一致的字段
        recordDTO.setUserId(applicationRecordReq.getUserId());

        // 根据userId获取用户信息并设置username
        SysUser user = userMapper.selectById(applicationRecordReq.getUserId());
        if (user != null) {
            recordDTO.setUsername(user.getUsername());
        }

        recordDTO.setDepartmentId(applicationRecordReq.getDepartmentId());
        recordDTO.setAssetName(applicationRecordReq.getAssetName());
        recordDTO.setAssetType(applicationRecordReq.getAssetType());
        recordDTO.setNum(applicationRecordReq.getNum());
        recordDTO.setUnits(applicationRecordReq.getUnit()); // 处理 units <-> unit 字段映射
        recordDTO.setBudgetPrice(applicationRecordReq.getBudgetPrice() != null ?
                new java.math.BigDecimal(applicationRecordReq.getBudgetPrice()) : null);
        recordDTO.setDescription(applicationRecordReq.getDescription());
        recordDTO.setFlowPath(applicationRecordReq.getFlowPath());
        recordDTO.setSpecification(applicationRecordReq.getSpecification());
        recordDTO.setRelateJobNo(applicationRecordReq.getRelateJobNo());

        // 设置工单号
        recordDTO.setJobNo(generateJobNo());

        // 设置状态为待审批(0)
        recordDTO.setStatus(0);

        // 设置创建时间
        recordDTO.setCreateTime(System.currentTimeMillis());

        // 设置更新时间
        recordDTO.setUpdateTime(System.currentTimeMillis());

        applicationRecordMapper.insert(recordDTO);
    }

    /**
     * 生成工单号
     *
     * @return 工单号
     */
    private String generateJobNo() {
        // 使用当前时间戳生成工单号
        return String.valueOf(System.currentTimeMillis());
    }
}
