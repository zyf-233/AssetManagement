package org.gzgs.assetmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.gzgs.assetmanagement.model.entity.SysReceiveRecord;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReceiveRecordMapper extends BaseMapper<SysReceiveRecord> {
    /**
     * 根据条件查询领用记录列表
     *
     * @param params 查询条件
     * @return 领用记录列表
     */
    List<SysReceiveRecord> selectListByCondition(Map<String, Object> params);

    /**
     * 根据条件统计领用记录数量
     *
     * @param params 查询条件
     * @return 记录总数
     */
    int countByCondition(Map<String, Object> params);

    /**
     * 根据条件查询审核列表
     *
     * @param params 查询条件
     * @return 领用记录列表
     */
    List<SysReceiveRecord> selectAuditListByCondition(Map<String, Object> params);

    /**
     * 根据条件统计审核记录数量
     *
     * @param params 查询条件
     * @return 记录总数
     */
    int countAuditByCondition(Map<String, Object> params);

    /**
     * 更新资产库存数量
     * @param assetCode 资产编号
     * @param reduceNum 扣减数量
     * @return 更新记录数
     */
    int reduceAssetStock(@Param("assetCode") String assetCode, @Param("reduceNum") Integer reduceNum);

    /**
     * 增加资产出库数量
     * @param assetCode 资产编号
     * @param addNum 增加数量
     * @return 更新记录数
     */
    int increaseAssetOutNum(@Param("assetCode") String assetCode, @Param("addNum") Integer addNum);

}