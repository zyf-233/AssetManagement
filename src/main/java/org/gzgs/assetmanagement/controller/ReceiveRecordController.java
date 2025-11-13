package org.gzgs.assetmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.config.RequireRole;
import org.gzgs.assetmanagement.model.requests.*;
import org.gzgs.assetmanagement.model.responses.FlowPathRes;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.model.responses.SysReceiveRecordListResp;
import org.gzgs.assetmanagement.service.ReceiveRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/sysReceiveRecord")
@Tag(name = "资产领用管理模块", description = "处理资产领用相关的操作")
@RequireRole({4, 10, 11, 12, 13, 14, 15}) // 默认需要任意角色访问
public class ReceiveRecordController {

    private final ReceiveRecordService receiveRecordService;

    public ReceiveRecordController(ReceiveRecordService receiveRecordService) {
        this.receiveRecordService = receiveRecordService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建资产领用记录", description = "提交资产领用记录")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以创建
    public ResponseEntity<ResponseRes<Object>> createReceiveRecord(
            @Parameter(description = "资产领用信息", required = true)
            @RequestBody SysReceiveRecordReq receiveRecordReq) {
        try {
            receiveRecordService.processAssetReceiveRecord(receiveRecordReq);
            return ResponseRes.success("资产领用创建成功");
        } catch (Exception e) {
            log.error("创建资产领用失败", e);
            return ResponseRes.error("资产领用创建失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    @Operation(summary = "获取资产领用记录列表", description = "根据条件查询资产领用记录列表")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看列表
    public ResponseEntity<ResponseRes<Object>> getReceiveRecordList(
            @Parameter(description = "资产编号") @RequestParam(required = false) String assetCode,
            @Parameter(description = "资产名称") @RequestParam(required = false) String assetName,
            @Parameter(description = "页", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页显示行数", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "状态：0：待审批；1：通过；-1：驳回；2：主动撤销；3：已领用；4：归还中；5：已归还")
            @RequestParam(required = false) Integer status) {
        try {
            ReceiveRecordListReq req = new ReceiveRecordListReq();
            req.setAssetCode(assetCode);
            req.setAssetName(assetName);
            req.setCurrent(current);
            req.setLimit(limit);
            req.setStatus(status);
            log.info("查询资产领用记录列表，查询条件: {}", req);

            Map<String, Object> result = receiveRecordService.getReceiveRecordList(req);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取资产领用记录列表失败", e);
            return ResponseRes.error("获取资产领用记录列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/auditList")
    @Operation(summary = "获取资产领用审核列表", description = "根据条件查询资产领用审核列表")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以查看审核列表
    public ResponseEntity<ResponseRes<Object>> getReceiveRecordAuditList(
            @Parameter(description = "审核结果：1：通过；-1：驳回；0：查全部") @RequestParam(required = false) Integer auditResult,
            @Parameter(description = "批量申请显示一条：1是") @RequestParam(required = false) Integer batchSingle,
            @Parameter(description = "页", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页显示行数", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "审批状态：0：待审批；1：已审批", required = true) @RequestParam Integer status,
            @Parameter(description = "用户id", required = true) @RequestParam Integer userId) {
        try {
            ReceiveRecordAuditListReq req = new ReceiveRecordAuditListReq();
            req.setAuditResult(auditResult);
            req.setBatchSingle(batchSingle);
            req.setCurrent(current);
            req.setLimit(limit);
            req.setStatus(status);
            req.setUserId(userId);
            log.info("查询资产领用审核列表，查询条件: {}", req);

            Map<String, Object> result = receiveRecordService.getReceiveRecordAuditList(req);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取资产领用审核列表失败", e);
            return ResponseRes.error("获取资产领用审核列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取资产领用详情", description = "根据ID查询资产领用详情信息")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看详情
    public ResponseEntity<ResponseRes<SysReceiveRecordListResp>> getReceiveRecordDetailWithLogs(
            @Parameter(description = "资产领用记录ID", required = true) @PathVariable Long id) {
        try {
            SysReceiveRecordListResp result = receiveRecordService.getReceiveRecordDetailWithLogs(id);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取资产领用详情失败", e);
            return ResponseRes.error(400, "获取资产领用详情失败: " + e.getMessage(), null);
        }
    }

    @GetMapping("/recall/{id}")
    @Operation(summary = "撤回资产申请", description = "撤回指定ID的资产申请")
    @RequireRole({4, 11, 14}) // 总经理、部门资产管理员、超级管理员可以撤回
    public ResponseEntity<ResponseRes<Object>> recallReceiveRecord(
            @Parameter(description = "资产领用记录ID", required = true) @PathVariable Long id) {
        try {
            receiveRecordService.recallReceiveRecord(id);
            return ResponseRes.success("资产申请撤回成功");
        } catch (Exception e) {
            log.error("撤回资产申请失败", e);
            return ResponseRes.error("撤回资产申请失败: " + e.getMessage());
        }
    }

    @GetMapping("/confirmReceive/{id}")
    @Operation(summary = "确认领用", description = "确认指定ID的资产领用")
    @RequireRole({4, 10, 14, 15}) // 总经理、集团资产管理员、超级管理员、综合管理部资产管理员可以确认领用
    public ResponseEntity<ResponseRes<Object>> confirmReceive(
            @Parameter(description = "资产领用记录ID", required = true) @PathVariable Long id) {
        try {
            receiveRecordService.confirmReceive(id);
            return ResponseRes.success("资产领用确认成功");
        } catch (Exception e) {
            log.error("确认资产领用失败", e);
            return ResponseRes.error("确认资产领用失败: " + e.getMessage());
        }
    }

    @PostMapping("/audit/{id}")
    @Operation(summary = "审核资产领用", description = "审核指定ID的资产领用申请")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以审核
    public ResponseEntity<ResponseRes<Object>> auditReceiveRecord(
            @Parameter(description = "资产领用记录ID", required = true) @PathVariable Long id,
            @Parameter(description = "审核信息", required = true) @RequestBody SysAuditLogReq auditLogReq) {
        try {
            receiveRecordService.auditReceiveRecord(id, auditLogReq);
            return ResponseRes.success("资产领用审核成功");
        } catch (Exception e) {
            log.error("审核资产领用失败", e);
            return ResponseRes.error("审核资产领用失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/batchAudit")
    @Operation(summary = "批量审核资产领用", description = "批量审核资产领用申请")
    @RequireRole({4, 12, 13, 14, 15}) // 总经理、综合部门主管领导、部门各级领导、超级管理员、综合管理部资产管理员可以批量审核
    public ResponseEntity<ResponseRes<Object>> batchAuditReceiveRecords(
            @Parameter(description = "批量审核信息", required = true) @RequestBody SysAuditLogBatchReq batchAuditReq) {
        try {
            receiveRecordService.batchAuditReceiveRecords(batchAuditReq);
            return ResponseRes.success("资产领用批量审核成功");
        } catch (Exception e) {
            log.error("批量审核资产领用失败", e);
            return ResponseRes.error("批量审核资产领用失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/audit/flow/{id}")
    @Operation(summary = "查询资产领用审批流列表", description = "查询指定资产领用记录的审批流程")
    @RequireRole({4, 10, 11, 12, 13, 14, 15}) // 所有角色都可以查看审批流
    public ResponseEntity<ResponseRes<Object>> getReceiveRecordAuditFlow(
            @Parameter(description = "资产领用记录ID", required = true) @PathVariable Long id) {
        try {
            List<FlowPathRes> result = receiveRecordService.getReceiveRecordAuditFlow(id);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("查询资产领用审批流列表失败", e);
            return ResponseRes.error("查询资产领用审批流列表失败: " + e.getMessage());
        }
    }
}