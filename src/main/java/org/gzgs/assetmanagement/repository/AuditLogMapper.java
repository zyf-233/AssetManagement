package org.gzgs.assetmanagement.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.gzgs.assetmanagement.model.dto.SysAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<SysAuditLog> {
}
