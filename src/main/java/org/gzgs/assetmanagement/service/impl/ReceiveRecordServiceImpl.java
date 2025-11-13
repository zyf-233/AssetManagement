package org.gzgs.assetmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.mapper.AuditLogMapper;
import org.gzgs.assetmanagement.mapper.ReceiveRecordMapper;
import org.gzgs.assetmanagement.mapper.UserMapper;
import org.gzgs.assetmanagement.model.entity.SysAuditLog;
import org.gzgs.assetmanagement.model.entity.SysReceiveRecord;
import org.gzgs.assetmanagement.model.entity.SysUser;
import org.gzgs.assetmanagement.model.requests.ReceiveRecordAuditListReq;
import org.gzgs.assetmanagement.model.requests.ReceiveRecordListReq;
import org.gzgs.assetmanagement.model.requests.SysAuditLogBatchReq;
import org.gzgs.assetmanagement.model.requests.SysAuditLogReq;
import org.gzgs.assetmanagement.model.requests.SysReceiveRecordReq;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.gzgs.assetmanagement.model.responses.SysReceiveRecordListResp;
import org.gzgs.assetmanagement.service.ReceiveRecordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ReceiveRecordServiceImpl implements ReceiveRecordService {
    
    private final UserMapper userMapper;
    private final ReceiveRecordMapper receiveRecordMapper;
    private final AuditLogMapper auditLogMapper;
    
    public ReceiveRecordServiceImpl(UserMapper userMapper, ReceiveRecordMapper receiveRecordMapper, AuditLogMapper auditLogMapper) {
        this.userMapper = userMapper;
        this.receiveRecordMapper = receiveRecordMapper;
        this.auditLogMapper = auditLogMapper;
    }
    
    @Override
    public void processAssetReceiveRecord(SysReceiveRecordReq receiveRecordReq) {
        // 传入的参数
        log.info("资产领用记录: {}", receiveRecordReq.toString());
        
        // 1. 验证数据有效性
        validateReceiveRecord(receiveRecordReq);
        
        // 2. 保存到数据库
        saveReceiveRecord(receiveRecordReq);
        
        // 3. 发送通知等（这里只是打印日志，实际项目中可能需要发送邮件或消息通知）
        log.info("资产领用创建成功，领用单号: {}", generateReceiveNo());
    }
    
    @Override
    public Map<String, Object> getReceiveRecordList(ReceiveRecordListReq req) {
        // 初始化分页对象
        Page<SysReceiveRecord> page = new Page<>();
        if (req.getCurrent() != null) {
            page.setCurrent(req.getCurrent());
        }
        if (req.getLimit() != null) {
            page.setSize(req.getLimit());
        }

        // 构建查询条件
        QueryWrapper<SysReceiveRecord> queryWrapper = new QueryWrapper<>();
        
        // 按资产编号模糊查询
        if (req.getAssetCode() != null && !req.getAssetCode().isEmpty()) {
            queryWrapper.like("asset_code", req.getAssetCode());
        }
        
        // 按资产名称模糊查询
        if (req.getAssetName() != null && !req.getAssetName().isEmpty()) {
            queryWrapper.like("asset_name", req.getAssetName());
        }
        
        // 按状态查询
        if (req.getStatus() != null) {
            queryWrapper.eq("status", req.getStatus());
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");

        // 执行分页查询
        Page<SysReceiveRecord> resultPage = receiveRecordMapper.selectPage(page, queryWrapper);

        // 封装返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", resultPage.getRecords());
        resultMap.put("total", resultPage.getTotal());
        resultMap.put("current", resultPage.getCurrent());
        resultMap.put("limit", resultPage.getSize());
        resultMap.put("pages", resultPage.getPages());

        return resultMap;
    }
    
    @Override
    public Map<String, Object> getReceiveRecordAuditList(ReceiveRecordAuditListReq req) {
        // 构建查询条件
        QueryWrapper<SysReceiveRecord> queryWrapper = new QueryWrapper<>();

        // 根据审批状态筛选
        if (req.getStatus() != null) {
            if (req.getStatus() == 0) {
                // 待审批
                queryWrapper.eq("status", 0);
            } else if (req.getStatus() == 1) {
                // 已审批
                queryWrapper.ne("status", 0);
            }
        }

        // 根据审核结果筛选
        if (req.getAuditResult() != null && req.getAuditResult() != 0) {
            queryWrapper.eq("status", req.getAuditResult());
        }

        // 根据用户ID筛选
        if (req.getUserId() != null) {
            queryWrapper.eq("user_id", req.getUserId());
        }

        // 处理分页
        int current = req.getCurrent() != null ? req.getCurrent() : 1;
        int size = req.getLimit() != null ? req.getLimit() : 10;

        // 执行分页查询
        Page<SysReceiveRecord> page = new Page<>(current, size);
        Page<SysReceiveRecord> resultPage = receiveRecordMapper.selectPage(page, queryWrapper);

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", resultPage.getRecords());
        resultMap.put("total", resultPage.getTotal());
        resultMap.put("current", resultPage.getCurrent());
        resultMap.put("limit", resultPage.getSize());
        resultMap.put("pages", resultPage.getPages());

        return resultMap;
    }
    
    @Override
    public SysReceiveRecordListResp getReceiveRecordDetailWithLogs(Long id) {
        // 1. 查询记录
        SysReceiveRecord record = receiveRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }

        // 2. 构造响应对象
        SysReceiveRecordListResp resp = new SysReceiveRecordListResp();
        
        // 复制基本属性
        resp.setId(record.getId());
        resp.setJobNo(record.getJobNo());
        resp.setUserId(record.getUserId());
        resp.setUsername(record.getUsername());
        resp.setDepartmentId(record.getDepartmentId());
        // TODO: 需要根据部门ID获取部门名称
        resp.setDepartmentName("");
        resp.setAssetName(record.getAssetName());
        resp.setAssetType(record.getAssetType());
        // TODO: 需要根据资产类别ID获取资产类别名称
        resp.setAssetTypeName("");
        resp.setAssetCode(record.getAssetCode());
        resp.setNum(record.getNum());
        resp.setUnits(record.getUnits());
        resp.setDescription(record.getDescription());
        resp.setFlowPath(record.getFlowPath());
        resp.setStatus(record.getStatus());
        // 设置状态文字
        resp.setStatusText(getStatusText(record.getStatus()));
        resp.setCreateTime(record.getCreateTime());
        resp.setUpdateTime(record.getUpdateTime());
        resp.setSpecification(record.getSpecification());
        resp.setUsedBy(record.getUsedBy());
        
        // 3. 查询审批日志
        QueryWrapper<SysAuditLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("related_id", id);
        queryWrapper.orderByAsc("audit_time");
        List<SysAuditLog> auditLogs = auditLogMapper.selectList(queryWrapper);
        resp.setSysAuditLogs(auditLogs);

        return resp;
    }
    
    @Override
    public void recallReceiveRecord(Long id) {
        // 1. 查询记录
        SysReceiveRecord record = receiveRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 2. 检查状态是否可以撤回
        // 只有待审批状态(0)的记录可以撤回
        if (record.getStatus() != 0) {
            throw new RuntimeException("只有待审批的申请才能撤回");
        }
        
        // 3. 更新状态为已撤回(2)
        record.setStatus(2);
        record.setUpdateTime(System.currentTimeMillis());
        
        // 4. 保存更新
        receiveRecordMapper.updateById(record);
    }
    
    @Override
    public void confirmReceive(Long id) {
        // 1. 查询记录
        SysReceiveRecord record = receiveRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 2. 检查状态是否可以通过
        // 只有审批通过状态(1)的记录可以确认领用
        if (record.getStatus() != 1) {
            throw new RuntimeException("只有审批通过的申请才能确认领用");
        }
        
        // 3. 更新状态为已领用(3)
        record.setStatus(3);
        record.setUpdateTime(System.currentTimeMillis());
        
        // 4. 保存更新
        receiveRecordMapper.updateById(record);
    }
    
    @Override
    public void auditReceiveRecord(Long id, SysAuditLogReq auditLogReq) {
        // 1. 查询记录
        SysReceiveRecord record = receiveRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 2. 检查状态是否可以审核
        // 只有待审批状态(0)的记录可以审核
        if (record.getStatus() != 0) {
            throw new RuntimeException("只有待审批的申请才能审核");
        }
        
        // 3. 检查审核参数
        if (auditLogReq.getAuditStatus() == null) {
            throw new RuntimeException("审核状态不能为空");
        }
        
        if (auditLogReq.getAuditBy() == null) {
            throw new RuntimeException("审核人员不能为空");
        }
        
        // 4. 更新记录状态
        record.setStatus(auditLogReq.getAuditStatus()); // 1通过，-1驳回
        record.setUpdateTime(System.currentTimeMillis());
        
        // 5. 保存记录更新
        receiveRecordMapper.updateById(record);
        
        // 6. 保存审核日志
        SysAuditLog auditLog = new SysAuditLog();
        auditLog.setRelatedId(id);
        auditLog.setAuditBy(auditLogReq.getAuditBy());
        auditLog.setAuditStatus(auditLogReq.getAuditStatus());
        auditLog.setReason(auditLogReq.getReason());
        auditLog.setAuditTime(System.currentTimeMillis());
        auditLogMapper.insert(auditLog);
    }
    
    @Override
    public void batchAuditReceiveRecords(SysAuditLogBatchReq batchAuditReq) {
        // 1. 检查参数
        if (batchAuditReq.getAuditStatus() == null) {
            throw new RuntimeException("审核状态不能为空");
        }
        
        if (batchAuditReq.getIdList() == null || batchAuditReq.getIdList().isEmpty()) {
            throw new RuntimeException("申请审批列表id集合不能为空");
        }
        
        // 2. 批量处理
        for (Integer id : batchAuditReq.getIdList()) {
            // 查询记录
            SysReceiveRecord record = receiveRecordMapper.selectById(Long.valueOf(id));
            if (record == null) {
                throw new RuntimeException("记录不存在，ID: " + id);
            }
            
            // 检查状态是否可以审核
            // 只有待审批状态(0)的记录可以审核
            if (record.getStatus() != 0) {
                throw new RuntimeException("只有待审批的申请才能审核，ID: " + id);
            }
            
            // 更新记录状态
            record.setStatus(batchAuditReq.getAuditStatus()); // 1通过，-1驳回
            record.setUpdateTime(System.currentTimeMillis());
            
            // 保存记录更新
            receiveRecordMapper.updateById(record);
        }
    }
    
    @Override
    public List<FlowPathRes> getReceiveRecordAuditFlow(Long id) {
        // 1. 查询记录
        SysReceiveRecord record = receiveRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 2. 查询审批日志
        QueryWrapper<SysAuditLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("related_id", id);
        queryWrapper.orderByAsc("audit_time");
        List<SysAuditLog> auditLogs = auditLogMapper.selectList(queryWrapper);
        
        // 3. 转换为FlowPathRes列表
        List<FlowPathRes> flowPathResList = new ArrayList<>();
        
        // 添加历史审批记录
        for (SysAuditLog auditLog : auditLogs) {
            FlowPathRes flowPathRes = new FlowPathRes();
            flowPathRes.setAuditStatus(auditLog.getAuditStatus());
            flowPathRes.setReason(auditLog.getReason());
            flowPathRes.setUserId(auditLog.getAuditBy());
            
            // 查询用户名
            SysUser user = userMapper.selectById(auditLog.getAuditBy());
            if (user != null) {
                flowPathRes.setUsername(user.getUsername());
                // TODO: 需要根据用户ID获取职位信息
                flowPathRes.setPostName("");
            }
            
            flowPathResList.add(flowPathRes);
        }
        
        return flowPathResList;
    }
    
    /**
     * 根据状态码获取状态文字
     * @param status 状态码
     * @return 状态文字
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审批";
            case 1: return "通过";
            case -1: return "驳回";
            case 2: return "主动撤销";
            case 3: return "已领用";
            case 4: return "归还中";
            case 5: return "已归还";
            default: return "未知";
        }
    }
    
    /**
     * 验证资产领用记录数据的有效性
     *
     * @param receiveRecordReq 资产领用记录
     */
    private void validateReceiveRecord(SysReceiveRecordReq receiveRecordReq) {
        // 验证领用人ID
        if (receiveRecordReq.getUserId() == null) {
            throw new IllegalArgumentException("领用人ID不能为空");
        }
        
        // 验证领用人是否存在
        SysUser user = userMapper.selectById(receiveRecordReq.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("指定的领用人不存在");
        }
        
        // 验证资产编号
        if (receiveRecordReq.getAssetCode() == null || receiveRecordReq.getAssetCode().isEmpty()) {
            throw new IllegalArgumentException("资产编号不能为空");
        }
        
        // 验证数量
        if (receiveRecordReq.getNum() == null || receiveRecordReq.getNum() <= 0) {
            throw new IllegalArgumentException("资产数量必须大于0");
        }
    }
    
    /**
     * 保存资产领用记录到数据库
     *
     * @param receiveRecordReq 资产领用记录请求参数
     */
    private void saveReceiveRecord(SysReceiveRecordReq receiveRecordReq) {
        SysReceiveRecord record = new SysReceiveRecord();
        
        // 设置基本属性
        record.setAssetCode(receiveRecordReq.getAssetCode());
        record.setDescription(receiveRecordReq.getDescription());
        record.setNum(receiveRecordReq.getNum());
        record.setUsedBy(receiveRecordReq.getUsedBy());
        record.setUserId(receiveRecordReq.getUserId());
        
        // 根据userId获取用户信息并设置username和departmentId
        SysUser user = userMapper.selectById(receiveRecordReq.getUserId());
        if (user != null) {
            record.setUsername(user.getUsername());
            // 如果用户有部门ID，则设置，否则设置默认值
            if (user.getDepartmentId() != null) {
                record.setDepartmentId(user.getDepartmentId());
            } else {
                record.setDepartmentId(0); // 设置默认部门ID为0
            }
        }
        
        // 设置其他可选字段的默认值
        if (StringUtils.hasText(receiveRecordReq.getAssetName())) {
            record.setAssetName(receiveRecordReq.getAssetName());
        } else {
            record.setAssetName("未指定资产名称");
        }
        
        if (receiveRecordReq.getAssetType() != null) {
            record.setAssetType(receiveRecordReq.getAssetType());
        } else {
            record.setAssetType(0); // 默认资产类别为0
        }
        
        if (StringUtils.hasText(receiveRecordReq.getUnits())) {
            record.setUnits(receiveRecordReq.getUnits());
        } else {
            record.setUnits("个"); // 默认单位为"个"
        }
        
        if (StringUtils.hasText(receiveRecordReq.getSpecification())) {
            record.setSpecification(receiveRecordReq.getSpecification());
        }
        
        // 设置系统属性
        record.setJobNo(generateReceiveNo());
        record.setStatus(0); // 默认状态为待审批
        record.setFlowPath(-1); // 默认审批流程结束，可根据实际需求修改
        
        long currentTime = System.currentTimeMillis();
        record.setCreateTime(currentTime);
        record.setUpdateTime(currentTime);
        
        // 保存到数据库
        receiveRecordMapper.insert(record);
    }
    
    /**
     * 生成领用单号
     *
     * @return 领用单号
     */
    private String generateReceiveNo() {
        return "RN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}