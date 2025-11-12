package org.gzgs.assetmanagement.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.gzgs.assetmanagement.model.dto.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 用户角色关联Mapper接口
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<SysUserRole> {
}
