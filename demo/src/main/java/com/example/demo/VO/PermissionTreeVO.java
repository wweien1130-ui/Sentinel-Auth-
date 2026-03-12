package com.example.demo.VO;

import com.example.demo.DTO.PermissionDTO.PermissionDTO;
import com.example.demo.Entity.Permissions;
import lombok.Data;

import java.util.List;

@Data
public class PermissionTreeVO {

    private Long id;
    private Long parentId;
    private String label;  // 对应前端的 label
    private String name;   // 对应后端的 name
    private String icon;
    private String code;
    private String type;
    private List<PermissionTreeVO> children;

    public static PermissionTreeVO fromEntity(Permissions entity) {
        PermissionTreeVO vo = new PermissionTreeVO();
        vo.setId(entity.getId());
        vo.setLabel(entity.getLevel() != null ? entity.getLabel() : entity.getName());
        vo.setName(entity.getName());
        vo.setIcon(entity.getIcon());
        vo.setCode(entity.getCode());
        vo.setType(entity.getType());

        // 确保只有有效的 parentId 才会被设置
        if (entity.getParentId() != null && entity.getParentId() != 0) {
            vo.setParentId(entity.getParentId());
        } else {
            vo.setParentId(null);
        }
        return vo;
    }
}
