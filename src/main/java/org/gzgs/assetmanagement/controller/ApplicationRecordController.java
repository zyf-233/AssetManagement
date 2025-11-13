package org.gzgs.assetmanagement.controller;

import org.gzgs.assetmanagement.config.RequireRole;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordReq;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordListReq;
import org.gzgs.assetmanagement.model.requests.AuditListReq;
import org.gzgs.assetmanagement.model.requests.SysAuditLogReq;
import org.gzgs.assetmanagement.model.requests.SysAuditLogBatchReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.model.responses.ApplicationRecordRes;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.gzgs.assetmanagement.service.ApplicationRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/sysApplicationRecord")
@Tag(name = "资产申请管理模块", description = "处理资产申请相关的操作")
@RequireRole({4, 10, 11, 12, 13, 14, 15}) // 默认需要任意角色访问
public class ApplicationRecordController {

    private final ApplicationRecordService applicationRecordService;

    public ApplicationRecordController(ApplicationRecordService applicationRecordService) {
        this.applicationRecordService = applicationRecordService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建资产申请", description = "提交资产申请记录")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以创建
    public ResponseEntity<ResponseRes<Object>> createApplicationRecord(
            @Parameter(description = "资产申请信息", required = true)
            @RequestBody ApplicationRecordReq applicationRecordReq) {
        try {
            applicationRecordService.processAssetApplicationRecord(applicationRecordReq);
            return ResponseRes.success("资产申请创建成功");
        } catch (Exception e) {
            log.error("创建资产申请失败", e);
            return ResponseRes.error("资产申请创建失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    @Operation(summary = "获取资产申请列表", description = "根据条件查询资产申请记录列表")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看列表
    public ResponseEntity<ResponseRes<Object>> getApplicationRecordList(
            @Parameter(description = "资产名称") @RequestParam(required = false) String assetName,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "部门ID") @RequestParam(required = false) String departmentId,
            @Parameter(description = "部门[必传参:登录接口返回的departmentIds]", required = true) @RequestParam String departmentIds,
            @Parameter(description = "每页显示行数", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "状态: 0-待审批; 1-通过; -1-驳回; 2-主动撤销; -2-审批中") @RequestParam(required = false) Integer status) {
        try {
            ApplicationRecordListReq req = new ApplicationRecordListReq();
            req.setAssetName(assetName);
            req.setCurrent(current);
            req.setDepartmentId(departmentId);
            req.setDepartmentIds(departmentIds);
            req.setLimit(limit);
            req.setStatus(status);
            log.info("查询条件: {}", req);

            // 这里应该从JWT中获取用户信息，包括部门信息
            // 为简化示例，这里传入null
            Map<String, Object> result = applicationRecordService.getApplicationRecordList(req);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取资产申请列表失败", e);
            return ResponseRes.error("获取资产申请列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取资产申请详情", description = "根据ID查询资产申请记录详情")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看详情
    public ResponseEntity<ResponseRes<Object>> getApplicationRecordDetail(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id) {
        try {
            ApplicationRecordRes record = applicationRecordService.getApplicationRecordDetailWithLogs(id);
            if (record == null) {
                return ResponseRes.error("未找到对应的资产申请记录");
            }
            return ResponseRes.success(record);
        } catch (Exception e) {
            log.error("获取资产申请详情失败", e);
            return ResponseRes.error("获取资产申请详情失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新资产申请记录", description = "根据ID更新资产申请记录")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以更新
    public ResponseEntity<ResponseRes<Object>> updateApplicationRecord(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id,
            @Parameter(description = "资产申请信息", required = true)
            @RequestBody ApplicationRecordReq applicationRecordReq) {
        try {
            applicationRecordService.updateApplicationRecord(id, applicationRecordReq);
            return ResponseRes.success("资产申请更新成功");
        } catch (Exception e) {
            log.error("更新资产申请失败", e);
            return ResponseRes.error("更新资产申请失败: " + e.getMessage());
        }
    }

    @GetMapping("/auditList")
    @Operation(summary = "获取资产申请审核列表", description = "根据条件查询资产申请审核记录列表")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以查看审核列表
    public ResponseEntity<ResponseRes<Object>> getAuditList(
            @Parameter(description = "审核结果：1：通过；-1：驳回；0：查全部") @RequestParam(required = false) Integer auditResult,
            @Parameter(description = "批量申请显示一条：1是") @RequestParam(required = false) Integer batchSingle,
            @Parameter(description = "页") @RequestParam(required = false, defaultValue = "1") Integer current,
            @Parameter(description = "每页显示行数") @RequestParam(required = false, defaultValue = "10") Integer limit,
            @Parameter(description = "审批状态：0：待审批；1：已审批", required = true) @RequestParam Integer status,
            @Parameter(description = "用户id", required = true) @RequestParam Integer userId) {
        try {
            AuditListReq req = new AuditListReq();
            req.setAuditResult(auditResult);
            req.setBatchSingle(batchSingle);
            req.setCurrent(current);
            req.setLimit(limit);
            req.setStatus(status);
            req.setUserId(userId);

            Map<String, Object> result = applicationRecordService.getAuditList(req);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取资产申请审核列表失败", e);
            return ResponseRes.error("获取资产申请审核列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/undo/{id}")
    @Operation(summary = "撤销资产申请", description = "主动撤销资产申请")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以撤销
    public ResponseEntity<ResponseRes<Object>> undoApplicationRecord(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id) {
        try {
            applicationRecordService.undoApplicationRecord(id);
            return ResponseRes.success("资产申请撤销成功");
        } catch (Exception e) {
            log.error("撤销资产申请失败", e);
            return ResponseRes.error("撤销资产申请失败: " + e.getMessage());
        }
    }

    @PostMapping("/audit/{id}")
    @Operation(summary = "审核资产申请", description = "审核资产申请记录")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以审核
    public ResponseEntity<ResponseRes<Object>> auditApplicationRecord(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id,
            @Parameter(description = "审核信息", required = true) @RequestBody SysAuditLogReq auditReq) {
        try {
            applicationRecordService.auditApplicationRecord(id, auditReq);
            return ResponseRes.success("资产申请审核成功");
        } catch (Exception e) {
            log.error("审核资产申请失败", e);
            return ResponseRes.error("审核资产申请失败: " + e.getMessage());
        }
    }

    @PutMapping("/batchAudit")
    @Operation(summary = "批量审核资产申请", description = "批量审核资产申请记录")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以批量审核
    public ResponseEntity<ResponseRes<Object>> batchAuditApplicationRecord(
            @Parameter(description = "批量审核信息", required = true) @RequestBody SysAuditLogBatchReq batchReq) {
        try {
            applicationRecordService.batchAuditApplicationRecord(batchReq);
            return ResponseRes.success("资产申请批量审核成功");
        } catch (Exception e) {
            log.error("批量审核资产申请失败", e);
            return ResponseRes.error("批量审核资产申请失败: " + e.getMessage());
        }
    }

    @GetMapping("/audit/flow/{id}")
    @Operation(summary = "查询资产申请审批流列表", description = "根据资产申请记录ID查询审批流列表")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看审批流
    public ResponseEntity<ResponseRes<List<FlowPathRes>>> getAuditFlowList(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id) {
        try {
            List<FlowPathRes> flowList = applicationRecordService.getAuditFlowList(id);
            return ResponseRes.success(flowList);
        } catch (Exception e) {
            log.error("查询资产申请审批流列表失败", e);
            return ResponseRes.error(400, "查询资产申请审批流列表失败: " + e.getMessage(), (List<FlowPathRes>) null);
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    @GetMapping("/downloadAddTemp")
    @Operation(summary = "下载资产申请模板", description = "下载添加资产申请的Excel模板文件")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以下载模板
    public ResponseEntity<?> downloadAddTemp() {
        try {
            InputStreamResource resource = applicationRecordService.generateApplicationTemplate();

            // 设置响应头
            HttpHeaders headersObj = new HttpHeaders();
            headersObj.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=asset_application_template.xlsx");
            headersObj.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);

            return ResponseEntity.ok()
                    .headers(headersObj)
                    .body(resource);
        } catch (IOException e) {
            log.error("生成资产申请模板失败", e);
            return ResponseRes.error("生成资产申请模板失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("下载资产申请模板失败", e);
            return ResponseRes.error("下载资产申请模板失败: " + e.getMessage());
        }
    }

    @PostMapping("/uploadAddTemp")
    @Operation(summary = "上传资产申请模板", description = "上传并解析资产申请Excel模板文件")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以上传模板
    public ResponseEntity<ResponseRes<Object>> uploadAddTemp(
            @Parameter(description = "Excel文件", required = true)
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseRes.error("上传文件不能为空");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            if (!"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(contentType)
                    && !".xlsx".equals(getFileExtension(file.getOriginalFilename()))) {
                return ResponseRes.error("请上传正确的Excel文件(.xlsx)");
            }

            int savedCount = applicationRecordService.saveApplicationRecordsFromExcel(file);
            return ResponseRes.success("成功上传并保存了 " + savedCount + " 条记录");
        } catch (Exception e) {
            log.error("上传资产申请模板失败", e);
            return ResponseRes.error("上传资产申请模板失败: " + e.getMessage());
        }
    }

    @GetMapping("/getByRelateJobNo/{relateJobNo}")
    @Operation(summary = "根据关联工单号查询资产申请详情", description = "根据关联工单号查询资产申请详情列表")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以根据关联工单号查询
    public ResponseEntity<ResponseRes<List<ApplicationRecordRes>>> getApplicationRecordsByRelateJobNo(
            @Parameter(description = "关联工单号", required = true) @PathVariable String relateJobNo) {
        try {
            List<ApplicationRecordRes> records = applicationRecordService.getApplicationRecordsByRelateJobNo(relateJobNo);
            return ResponseRes.success(records);
        } catch (Exception e) {
            log.error("根据关联工单号查询资产申请详情失败", e);
            return ResponseRes.error(400, "查询失败: " + e.getMessage(), null);
        }
    }
}