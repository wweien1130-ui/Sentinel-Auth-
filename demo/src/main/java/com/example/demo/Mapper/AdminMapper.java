package com.example.demo.Mapper;

import com.example.demo.Entity.Admin;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 管理员表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

}