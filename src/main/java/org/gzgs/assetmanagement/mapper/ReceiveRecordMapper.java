package org.gzgs.assetmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.gzgs.assetmanagement.model.entity.SysReceiveRecord;

@Mapper
public interface ReceiveRecordMapper extends BaseMapper<SysReceiveRecord> {
}