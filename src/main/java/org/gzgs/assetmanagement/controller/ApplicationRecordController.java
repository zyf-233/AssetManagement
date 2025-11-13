package org.gzgs.assetmanagement.controller;

import org.gzgs.assetmanagement.model.entity.SysApplicationRecord;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordReq;
import org.gzgs.assetmanagement.model.requests.ApplicationRecordListReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.service.ApplicationRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/sysApplicationRecord")
@Tag(name = "资产申请管理模块", description = "处理资产申请相关的操作")
public class ApplicationRecordController {

    private final ApplicationRecordService applicationRecordService;

    public ApplicationRecordController(ApplicationRecordService applicationRecordService) {
        this.applicationRecordService = applicationRecordService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建资产申请", description = "提交资产申请记录")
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

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取资产申请详情", description = "根据ID查询资产申请记录详情")
    public ResponseEntity<ResponseRes<Object>> getApplicationRecordDetail(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id) {
        try {
            SysApplicationRecord record = applicationRecordService.getApplicationRecordById(id);
            if (record == null) {
                return ResponseRes.error("未找到对应的资产申请记录");
            }
            return ResponseRes.success(record);
        } catch (Exception e) {
            log.error("获取资产申请详情失败", e);
            return ResponseRes.error("获取资产申请详情失败: " + e.getMessage());
        }
    }
}
