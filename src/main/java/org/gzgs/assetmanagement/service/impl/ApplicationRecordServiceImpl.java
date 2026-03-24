package org.gzgs.assetmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.gzgs.assetmanagement.mapper.PurchaseRecordMapper;
import org.gzgs.assetmanagement.model.entity.SysApplicationRecord;
import org.gzgs.assetmanagement.model.entity.SysAuditLog;
import org.gzgs.assetmanagement.model.entity.SysPurchaseRecord;
import org.gzgs.assetmanagement.model.entity.SysUser;
import org.gzgs.assetmanagement.model.requests.*;
import org.gzgs.assetmanagement.model.responses.ApplicationRecordRes;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.gzgs.assetmanagement.mapper.ApplicationRecordMapper;
import org.gzgs.assetmanagement.mapper.AuditLogMapper;
import org.gzgs.assetmanagement.mapper.UserMapper;
import org.gzgs.assetmanagement.service.ApplicationRecordService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class ApplicationRecordServiceImpl implements ApplicationRecordService {

    private final UserMapper userMapper; // 用户信息
    private final ApplicationRecordMapper applicationRecordMapper; // 资产申请记录
    private final AuditLogMapper auditLogMapper; // 审核日志
    private final PurchaseRecordMapper purchaseRecordMapper;

    /**
     * 构造函数，注入依赖
     *
     * @param userMapper              用户信息
     * @param applicationRecordMapper 资产申请记录
     * @param auditLogMapper          审核日志
     */
    private ApplicationRecordServiceImpl(UserMapper userMapper, ApplicationRecordMapper applicationRecordMapper, AuditLogMapper auditLogMapper, PurchaseRecordMapper purchaseRecordMapper) {
        this.userMapper = userMapper;
        this.applicationRecordMapper = applicationRecordMapper;
        this.auditLogMapper = auditLogMapper;
        this.purchaseRecordMapper = purchaseRecordMapper;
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

        queryWrapper.orderByDesc("create_time");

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
    public ApplicationRecordRes getApplicationRecordDetailWithLogs(String id) {
        // 查询资产申请记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            return null;
        }

        // 构造响应对象
        ApplicationRecordRes resp = new ApplicationRecordRes();
        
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
        resp.setNum(record.getNum());
        resp.setUnits(record.getUnits());
        resp.setBudgetPrice(record.getBudgetPrice());
        resp.setDescription(record.getDescription());
        resp.setFlowPath(record.getFlowPath());
        resp.setStatus(record.getStatus());
        // 设置状态文字
        resp.setStatusText(getStatusText(record.getStatus()));
        resp.setCreateTime(record.getCreateTime());
        resp.setUpdateTime(record.getUpdateTime());
        resp.setSpecification(record.getSpecification());
        resp.setRelateJobNo(record.getRelateJobNo());
        // 计算总价
        if (record.getBudgetPrice() != null && record.getNum() != null) {
            resp.setTotalPrice(record.getBudgetPrice().multiply(new java.math.BigDecimal(record.getNum())));
        }

        // 查询审批日志
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysAuditLog> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("related_id", id);
        queryWrapper.orderByAsc("audit_time");
        List<SysAuditLog> auditLogs = auditLogMapper.selectList(queryWrapper);
        resp.setSysAuditLogs(auditLogs);

        return resp;
    }

    /**
     * 根据状态码获取状态文字
     * @param status 状态码
     * @return 状态文字
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0, -2 -> "审批中";
            case 1 -> "通过";
            case -1 -> "驳回";
            case 2 -> "主动撤销";
            default -> "未知";
        };
    }

    @Override
    public void updateApplicationRecord(String id, ApplicationRecordReq applicationRecordReq) {
        // 1. 查询记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }

        // 2. 验证数据有效性（仅验证提供的字段）
        validateUpdateApplicationRecord(applicationRecordReq);

        // 3. 更新记录
        // 只有当字段不为null时才更新
        if (applicationRecordReq.getUserId() != null) {
            // 根据userId获取用户信息并设置username
            SysUser user = userMapper.selectById(applicationRecordReq.getUserId());
            if (user != null) {
                record.setUsername(user.getUsername());
            }
            record.setUserId(applicationRecordReq.getUserId());
        }
        
        if (applicationRecordReq.getDepartmentId() != null) {
            record.setDepartmentId(applicationRecordReq.getDepartmentId());
        }
        
        if (applicationRecordReq.getAssetName() != null) {
            record.setAssetName(applicationRecordReq.getAssetName());
        }
        
        if (applicationRecordReq.getAssetType() != null) {
            record.setAssetType(applicationRecordReq.getAssetType());
        }
        
        if (applicationRecordReq.getNum() != null) {
            record.setNum(applicationRecordReq.getNum());
        }
        
        // 处理 units <-> unit 字段映射
        if (applicationRecordReq.getUnit() != null) {
            record.setUnits(applicationRecordReq.getUnit());
        }
        
        if (applicationRecordReq.getBudgetPrice() != null) {
            record.setBudgetPrice(new java.math.BigDecimal(applicationRecordReq.getBudgetPrice()));
        }
        
        if (applicationRecordReq.getDescription() != null) {
            record.setDescription(applicationRecordReq.getDescription());
        }
        
        if (applicationRecordReq.getSpecification() != null) {
            record.setSpecification(applicationRecordReq.getSpecification());
        }
        
        // 设置更新时间
        record.setUpdateTime(System.currentTimeMillis());

        applicationRecordMapper.updateById(record);
    }

    @Override
    public Map<String, Object> getAuditList(AuditListReq req) {
        // 构建查询条件
        QueryWrapper<SysApplicationRecord> queryWrapper = new QueryWrapper<>();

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
        IPage<SysApplicationRecord> page = new Page<>(current, size);
        IPage<SysApplicationRecord> resultPage = applicationRecordMapper.selectPage(page, queryWrapper);

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", resultPage.getRecords());
        resultMap.put("total", resultPage.getTotal());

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
     * 验证更新资产申请记录数据的有效性（仅验证提供的字段）
     *
     * @param applicationRecordReq 资产申请记录
     */
    private void validateUpdateApplicationRecord(ApplicationRecordReq applicationRecordReq) {
        // 如果提供了用户ID，则验证用户是否存在
        if (applicationRecordReq.getUserId() != null) {
            SysUser user = userMapper.selectById(applicationRecordReq.getUserId());
            if (user == null) {
                throw new IllegalArgumentException("指定的申请人不存在");
            }
        }

        // 验证数量（如果提供）
        if (applicationRecordReq.getNum() != null && applicationRecordReq.getNum() <= 0) {
            throw new IllegalArgumentException("资产数量必须大于0");
        }

        // 验证预算单价（如果提供）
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
    
    @Override
    public void undoApplicationRecord(String id) {
        // 1. 查询记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 检查是否可以撤销（只有在待审批状态下才能撤销）
        if (record.getStatus() != 0) {
            throw new RuntimeException("只能撤销待审批的申请");
        }
        
        // 2. 更新状态为撤销（2）
        record.setStatus(2);
        record.setUpdateTime(System.currentTimeMillis());
        
        applicationRecordMapper.updateById(record);
    }
    
    @Override
    public void auditApplicationRecord(String id, SysAuditLogReq auditReq) {
        // 1. 查询记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        // 检查是否可以审核（只有在待审批状态下才能审核）
        if (record.getStatus() != 0) {
            throw new RuntimeException("只能审核待审批的申请");
        }
        
        // 检查审核状态是否有效
        if (auditReq.getAuditStatus() == null || 
            (auditReq.getAuditStatus() != 1 && auditReq.getAuditStatus() != -1)) {
            throw new RuntimeException("审核状态无效，只能是1(通过)或-1(驳回)");
        }
        
        // 2. 更新申请记录状态和审批流程
        // 如果审核被驳回，直接结束审批流程
        if (auditReq.getAuditStatus() == -1) {
            record.setStatus(-1); // 驳回状态
            record.setFlowPath(-1); // 结束审批流程
        } 
        // 如果审核通过，需要判断是否还有下一级审批人
        else {
            // 从请求中获取下一个审批人ID，如果没有则认为审批流程结束
            if (auditReq.getFlowPath() != null) {
                // 还有下一级审批人
                record.setFlowPath(auditReq.getFlowPath());
                // 状态保持为0（待审批），等待下一个审批人处理
            } else {
                // 没有下一级审批人，审批流程结束
                record.setStatus(1); // 通过状态
                record.setFlowPath(-1); // 结束审批流程
                createPurchaseRecord(record);
            }
        }
        
        record.setUpdateTime(System.currentTimeMillis());
        applicationRecordMapper.updateById(record);
        
        // 3. 记录审核日志
        SysAuditLog auditLog = new SysAuditLog();
        auditLog.setRelatedId(Long.valueOf(id));
        auditLog.setType(1); // 资产申请类型
        auditLog.setAuditBy(auditReq.getAuditBy());
        
        // 获取审核人姓名
        if (auditReq.getAuditBy() != null) {
            SysUser auditUser = userMapper.selectById(auditReq.getAuditBy());
            if (auditUser != null) {
                auditLog.setAuditName(auditUser.getUsername());
            }
        }
        
        auditLog.setAuditStatus(auditReq.getAuditStatus());
        auditLog.setReason(auditReq.getReason());
        auditLog.setAuditTime(System.currentTimeMillis());
        
        auditLogMapper.insert(auditLog);
    }

    /**
     * 根据资产申请记录创建采购记录
     * @param applicationRecord 资产申请记录
     */
    private void createPurchaseRecord(SysApplicationRecord applicationRecord) {
        // 这里应该注入采购记录服务或者mapper
        // 由于当前类中没有采购记录相关的mapper，建议通过其他方式实现

        // 示例伪代码:

    SysPurchaseRecord purchaseRecord = new SysPurchaseRecord();
    purchaseRecord.setAssetCode(generateJobNo()); // 生成资产编码
    purchaseRecord.setJobNo(applicationRecord.getJobNo()); // 使用相同的工单号
    purchaseRecord.setBuyer(applicationRecord.getUserId()); // 采购人设为申请人
    purchaseRecord.setUserId(applicationRecord.getUserId());
    purchaseRecord.setUsername(applicationRecord.getUsername());
    purchaseRecord.setDepartmentId(applicationRecord.getDepartmentId());
    purchaseRecord.setAssetName(applicationRecord.getAssetName());
    purchaseRecord.setAssetType(applicationRecord.getAssetType());
    purchaseRecord.setBudgetNum(applicationRecord.getNum());
    purchaseRecord.setBudgetPrice(applicationRecord.getBudgetPrice());
    purchaseRecord.setUnits(applicationRecord.getUnits());
    purchaseRecord.setDescription(applicationRecord.getDescription());
    purchaseRecord.setPurchaseStatus(0); // 采购中
    purchaseRecord.setCreateTime(System.currentTimeMillis());
    purchaseRecord.setUpdateTime(System.currentTimeMillis());
    purchaseRecord.setSpecification(applicationRecord.getSpecification());

    // 需要注入purchaseRecordMapper来保存记录
    purchaseRecordMapper.insert(purchaseRecord);

    }
    
    @Override
    public void batchAuditApplicationRecord(SysAuditLogBatchReq batchReq) {
        // 检查参数
        if (batchReq.getIdList() == null || batchReq.getIdList().isEmpty()) {
            throw new RuntimeException("申请ID列表不能为空");
        }
        
        if (batchReq.getAuditStatus() == null || 
            (batchReq.getAuditStatus() != 1 && batchReq.getAuditStatus() != -1)) {
            throw new RuntimeException("审核状态无效，只能是1(通过)或-1(驳回)");
        }
        
        // 批量处理每个申请
        for (Integer id : batchReq.getIdList()) {
            // 查询记录
            SysApplicationRecord record = applicationRecordMapper.selectById(String.valueOf(id));
            if (record == null) {
                throw new RuntimeException("记录不存在，ID: " + id);
            }
            
            // 检查是否可以审核（只有在待审批状态下才能审核）
            if (record.getStatus() != 0) {
                throw new RuntimeException("只能审核待审批的申请，ID: " + id);
            }
            
            // 更新申请记录状态
            // 如果审核被驳回，直接结束审批流程
            if (batchReq.getAuditStatus() == -1) {
                record.setStatus(-1); // 驳回状态
                record.setFlowPath(-1); // 结束审批流程
            } else {
                // 审核通过，结束审批流程
                record.setStatus(1); // 通过状态
                record.setFlowPath(-1); // 结束审批流程
                createPurchaseRecord(record);
            }
            
            record.setUpdateTime(System.currentTimeMillis());
            applicationRecordMapper.updateById(record);
            
            // 记录审核日志
            SysAuditLog auditLog = new SysAuditLog();
            auditLog.setRelatedId(Long.valueOf(id));
            auditLog.setType(1); // 资产申请类型
            // 注意：批量操作中无法确定具体的审核人，因此auditBy和auditName会留空
            auditLog.setAuditStatus(batchReq.getAuditStatus());
            auditLog.setAuditTime(System.currentTimeMillis());
            
            auditLogMapper.insert(auditLog);
        }
    }
    
    /**
     * 获取下一个审批人ID
     * 目前系统没有实现完整的审批流程配置，所以直接返回null表示审批结束
     * 
     * @param record 当前申请记录
     * @param currentApproverId 当前审批人ID
     * @return 下一个审批人ID，如果没有则返回null
     */
    private Integer getNextApproverId(SysApplicationRecord record, Integer currentApproverId) {
        // 目前系统没有实现完整的审批流程配置，所以直接返回null表示审批结束
        return null;
    }
    
    @Override
    public List<FlowPathRes> getAuditFlowList(String id) {
        // 1. 查询资产申请记录
        SysApplicationRecord record = applicationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("资产申请记录不存在");
        }
        
        // 2. 查询该申请的所有审批日志，按时间升序排列
        QueryWrapper<SysAuditLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("related_id", id);
        queryWrapper.orderByAsc("audit_time");
        List<SysAuditLog> auditLogs = auditLogMapper.selectList(queryWrapper);
        
        // 3. 构造返回结果
        return getFlowPathResps(auditLogs);
    }

    /**
     * 将审批日志转换为FlowPathRes对象
     *
     * @param auditLogs 审批日志列表
     * @return FlowPathRes对象列表
     */
    private static List<FlowPathRes> getFlowPathResps(List<SysAuditLog> auditLogs) {
        List<FlowPathRes> flowPathResList = new ArrayList<>();

        // 4. 将审批日志转换为FlowPathRes对象
        for (SysAuditLog auditLog : auditLogs) {
            FlowPathRes flowPathRes = new FlowPathRes();
            flowPathRes.setAuditStatus(auditLog.getAuditStatus());
            flowPathRes.setReason(auditLog.getReason());
            flowPathRes.setUserId(auditLog.getAuditBy());
            flowPathRes.setUsername(auditLog.getAuditName());
            // 注意：目前数据库中没有职位信息，所以postName设为空
            flowPathRes.setPostName("");
            flowPathResList.add(flowPathRes);
        }
        return flowPathResList;
    }
    
    @Override
    public List<ApplicationRecordRes> getApplicationRecordsByRelateJobNo(String relateJobNo) {
        // 1. 根据relateJobNo查询资产申请记录列表
        QueryWrapper<SysApplicationRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("relate_job_no", relateJobNo);
        List<SysApplicationRecord> records = applicationRecordMapper.selectList(queryWrapper);

        // 2. 转换为ApplicationRecordRes列表
        List<ApplicationRecordRes> result = new ArrayList<>();
        for (SysApplicationRecord record : records) {
            ApplicationRecordRes resp = new ApplicationRecordRes();
            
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
            resp.setNum(record.getNum());
            resp.setUnits(record.getUnits());
            resp.setBudgetPrice(record.getBudgetPrice());
            resp.setDescription(record.getDescription());
            resp.setFlowPath(record.getFlowPath());
            resp.setStatus(record.getStatus());
            // 设置状态文字
            resp.setStatusText(getStatusText(record.getStatus()));
            resp.setCreateTime(record.getCreateTime());
            resp.setUpdateTime(record.getUpdateTime());
            resp.setSpecification(record.getSpecification());
            resp.setRelateJobNo(record.getRelateJobNo());
            // 计算总价
            if (record.getBudgetPrice() != null && record.getNum() != null) {
                resp.setTotalPrice(record.getBudgetPrice().multiply(new java.math.BigDecimal(record.getNum())));
            }

            // 查询审批日志
            QueryWrapper<SysAuditLog> auditLogQueryWrapper = new QueryWrapper<>();
            auditLogQueryWrapper.eq("related_id", record.getId());
            auditLogQueryWrapper.orderByAsc("audit_time");
            List<SysAuditLog> auditLogs = auditLogMapper.selectList(auditLogQueryWrapper);
            resp.setSysAuditLogs(auditLogs);

            result.add(resp);
        }

        return result;
    }


}

