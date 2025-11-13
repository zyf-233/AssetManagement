package org.gzgs.assetmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.gzgs.assetmanagement.model.entity.SysDepartment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DepartmentMapper extends BaseMapper<SysDepartment> {
}
