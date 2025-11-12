package org.gzgs.assetmanagement.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.gzgs.assetmanagement.model.dto.SysApplicationRecord;

@Mapper
public interface ApplicationRecordMapper extends BaseMapper<SysApplicationRecord> {
}
