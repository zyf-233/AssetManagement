package org.gzgs.assetmanagement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.gzgs.assetmanagement.mapper.PurchaseRecordMapper;
import org.gzgs.assetmanagement.model.entity.SysPurchaseRecord;
import org.gzgs.assetmanagement.model.requests.PurchaseRecordListReq;
import org.gzgs.assetmanagement.model.requests.SysPurchaseConfirmReq;
import org.gzgs.assetmanagement.service.PurchaseRecordService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PurchaseRecordServiceImpl extends ServiceImpl<PurchaseRecordMapper, SysPurchaseRecord> implements PurchaseRecordService {

    @Override
    public Map<String, Object> getPurchaseRecordList(PurchaseRecordListReq req) {
        // 初始化分页对象
        Page<SysPurchaseRecord> page = new Page<>();
        if (req.getCurrent() != null) {
            page.setCurrent(req.getCurrent());
        }
        if (req.getLimit() != null) {
            page.setSize(req.getLimit());
        }

        // 构建查询条件
        QueryWrapper<SysPurchaseRecord> queryWrapper = new QueryWrapper<>();
        
        // 按资产名称模糊查询
        if (req.getAssetName() != null && !req.getAssetName().isEmpty()) {
            queryWrapper.like("asset_name", req.getAssetName());
        }
        
        // 按采购状态查询
        if (req.getPurchaseStatus() != null) {
            queryWrapper.eq("purchase_status", req.getPurchaseStatus());
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");

        // 执行分页查询
        Page<SysPurchaseRecord> resultPage = this.page(page, queryWrapper);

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
    public boolean confirmPurchase(Long id, SysPurchaseConfirmReq req) {
        // 根据ID查询采购记录
        SysPurchaseRecord record = this.getById(id);
        if (record == null) {
            return false;
        }
        
        // 更新实际信息
        record.setActualAssetName(req.getActualAssetName());
        record.setActualAssetType(req.getActualAssetType());
        record.setActualNum(req.getActualNum());
        record.setActualPrice(req.getActualPrice());
        record.setSpecification(req.getActualSpecification());
        record.setActualTotalMount(req.getActualTotalMount());
        record.setActualUnits(req.getActualUnits());
        record.setBuyDescription(req.getBuyDescription());
        record.setPurchaseTime(req.getPurchaseTime());
        
        // 设置采购状态为已完成
        record.setPurchaseStatus(1);
        
        // 更新时间
        record.setUpdateTime(System.currentTimeMillis() / 1000);
        
        // 保存更新
        return this.updateById(record);
    }
}