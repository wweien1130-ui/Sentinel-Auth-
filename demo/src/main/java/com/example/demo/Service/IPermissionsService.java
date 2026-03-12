package com.example.demo.Service;

import com.example.demo.DTO.PermissionDTO.PermissionDTO;
import com.example.demo.Entity.Permissions;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.VO.PermissionTreeVO;

import java.util.List;

/**
 * <p>
 * 权限表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
public interface IPermissionsService extends IService<Permissions> {

    List<PermissionTreeVO> queryTreeList();

    void add(PermissionDTO pd);

}
