package org.gzgs.assetmanagement.controller;

import org.gzgs.assetmanagement.model.dto.SysApplicationRecord;
import org.gzgs.assetmanagement.model.req.ApplicationRecordReq;
import org.gzgs.assetmanagement.model.vo.ResponseVO;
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
    public ResponseEntity<ResponseVO<Object>> createApplicationRecord(
            @Parameter(description = "资产申请信息", required = true)
            @RequestBody ApplicationRecordReq applicationRecordReq) {
        try {
            applicationRecordService.processAssetApplicationRecord(applicationRecordReq);
            return ResponseVO.success("资产申请创建成功");
        } catch (Exception e) {
            log.error("创建资产申请失败", e);
            return ResponseVO.error("资产申请创建失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    @Operation(summary = "获取资产申请列表", description = "根据条件查询资产申请记录列表")
    public ResponseEntity<ResponseVO<Object>> getApplicationRecordList(
            @Parameter(description = "工单号", example = "123456") @RequestParam(required = false) String jobNo,
            @Parameter(description = "申请人姓名") @RequestParam(required = false) String username,
            @Parameter(description = "资产名称") @RequestParam(required = false) String assetName,
            @Parameter(description = "资产类别") @RequestParam(required = false) Integer assetType,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "部门ID") @RequestParam(required = false) Integer departmentId) {

        try {
            // 这里应该从JWT中获取用户信息，包括部门信息
            // 为简化示例，这里传入null
            Map<String, Object> result = applicationRecordService.getApplicationRecordList(
                    jobNo, username, assetName, assetType, status, departmentId, null);
            return ResponseVO.success(result);
        } catch (Exception e) {
            log.error("获取资产申请列表失败", e);
            return ResponseVO.error("获取资产申请列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取资产申请详情", description = "根据ID查询资产申请记录详情")
    public ResponseEntity<ResponseVO<Object>> getApplicationRecordDetail(
            @Parameter(description = "资产申请记录ID", required = true) @PathVariable String id) {
        try {
            SysApplicationRecord record = applicationRecordService.getApplicationRecordById(id);
            if (record == null) {
                return ResponseVO.error("未找到对应的资产申请记录");
            }
            return ResponseVO.success(record);
        } catch (Exception e) {
            log.error("获取资产申请详情失败", e);
            return ResponseVO.error("获取资产申请详情失败: " + e.getMessage());
        }
    }
}
