package org.gzgs.assetmanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.gzgs.assetmanagement.config.RequireRole;
import org.gzgs.assetmanagement.model.requests.PurchaseRecordListReq;
import org.gzgs.assetmanagement.model.requests.SysPurchaseConfirmReq;
import org.gzgs.assetmanagement.model.responses.ResponseRes;
import org.gzgs.assetmanagement.service.PurchaseRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/sysPurchaseRecord")
@Tag(name = "采购记录管理模块", description = "处理采购记录相关的操作")
@RequireRole({4, 10, 14, 15}) // 总经理、集团资产管理员、超级管理员、综合管理部资产管理员可以访问
public class PurchaseRecordController {

    private final PurchaseRecordService purchaseRecordService;

    public PurchaseRecordController(PurchaseRecordService purchaseRecordService) {
        this.purchaseRecordService = purchaseRecordService;
    }

    @GetMapping("/list")
    @Operation(summary = "获取采购记录列表", description = "根据条件查询采购记录列表")
    @RequireRole({4, 10, 12, 14, 15}) // 总经理、集团资产管理员、综合部门主管领导、超级管理员、综合管理部资产管理员可以查看列表
    public ResponseEntity<ResponseRes<Object>> getPurchaseRecordList(
            @Parameter(description = "资产名称") @RequestParam(required = false) String assetName,
            @Parameter(description = "页", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页显示行数", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "采购状态: 0-采购中; 1-采购完成已入库") @RequestParam(required = false) Integer purchaseStatus) {
        try {
            PurchaseRecordListReq req = new PurchaseRecordListReq();
            req.setAssetName(assetName);
            req.setCurrent(current);
            req.setLimit(limit);
            req.setPurchaseStatus(purchaseStatus);
            log.info("查询采购记录列表，查询条件: {}", req);

            Map<String, Object> result = purchaseRecordService.getPurchaseRecordList(req);
            return ResponseRes.success(result);
        } catch (Exception e) {
            log.error("获取采购记录列表失败", e);
            return ResponseRes.error("获取采购记录列表失败: " + e.getMessage());
        }
    }

    @PostMapping("/confirm/{id}")
    @Operation(summary = "确认采购", description = "确认采购并更新相关信息")
    @RequireRole({4, 10, 14, 15}) // 总经理、集团资产管理员、超级管理员、综合管理部资产管理员可以确认采购
    public ResponseEntity<ResponseRes<Object>> confirmPurchase(
            @Parameter(description = "采购记录ID") @PathVariable Long id,
            @RequestBody SysPurchaseConfirmReq req) {
        try {
            log.info("确认采购，ID: {}, 请求参数: {}", id, req);
            
            boolean result = purchaseRecordService.confirmPurchase(id, req);
            if (result) {
                return ResponseRes.success("采购确认成功");
            } else {
                return ResponseRes.error("采购确认失败，未找到对应的采购记录");
            }
        } catch (Exception e) {
            log.error("确认采购失败", e);
            return ResponseRes.error("确认采购失败: " + e.getMessage());
        }
    }
}