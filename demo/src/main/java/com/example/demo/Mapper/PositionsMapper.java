package com.example.demo.Mapper;

import com.example.demo.Entity.Positions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 职位表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
public interface PositionsMapper extends BaseMapper<Positions> {

    List<Positions> selectPositionWithDepartment(Positions params);

    List<Positions> selectAllPositions();
}
