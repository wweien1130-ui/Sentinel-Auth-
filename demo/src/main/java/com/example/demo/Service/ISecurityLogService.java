package com.example.demo.Service;

import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.VO.LoginDeviceVO;
import com.example.demo.VO.SecurityLogVO;
import com.example.demo.Entity.SecurityLog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;

import java.util.Map;

/**
 * <p>
 * 安全日志表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
public interface ISecurityLogService extends IService<SecurityLog> {

    /**
     * 修改密码
     *
     * @param adminId           管理员ID
     * @param changePasswordDTO 修改密码DTO
     */
    void changePassword(long adminId, ChangePasswordDTO changePasswordDTO);

    PageInfo<SecurityLogVO> getLoginLogs(int pageNum, int pageSize);

    PageInfo<LoginDeviceVO> getAllLoginDevices(int pageNum, int pageSize);

    void forceLogout(Map<String, String> params);
}