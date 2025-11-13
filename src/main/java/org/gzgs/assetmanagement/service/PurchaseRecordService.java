package org.gzgs.assetmanagement.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.gzgs.assetmanagement.model.entity.SysPurchaseRecord;
import org.gzgs.assetmanagement.model.requests.PurchaseRecordListReq;
import org.gzgs.assetmanagement.model.requests.SysPurchaseConfirmReq;

import java.util.Map;

public interface PurchaseRecordService extends IService<SysPurchaseRecord> {
    
    /**
     * 获取采购记录列表
     * @param req 查询条件
     * @return 分页结果
     */
    Map<String, Object> getPurchaseRecordList(PurchaseRecordListReq req);
    
    /**
     * 确认采购
     * @param id 采购记录ID
     * @param req 确认采购请求参数
     * @return 是否成功
     */
    boolean confirmPurchase(Long id, SysPurchaseConfirmReq req);
}