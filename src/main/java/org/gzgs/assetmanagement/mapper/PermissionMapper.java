package org.gzgs.assetmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.gzgs.assetmanagement.model.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper extends BaseMapper<SysPermission> {
}
