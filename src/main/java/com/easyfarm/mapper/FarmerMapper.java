package com.easyfarm.mapper;

import com.easyfarm.entity.Farmer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 农户资料表 Mapper 接口
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@Mapper
public interface FarmerMapper extends BaseMapper<Farmer> {

}
