package com.example.demo.DTO.PermissionDTO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.example.demo.Entity.Permissions;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.security.Permission;
import java.util.List;

@Data
public class PermissionDTO {
    /**
     * 权限ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限编码
     */
    private String code;

    /**
     * 类型：MENU-菜单，BUTTON-按钮，API-接口
     */
    private String type;

    /**
     * 父级权限ID，0表示顶级权限
     */
    private Long parentId;

    @TableField(exist = false)
    private List<Permissions> children;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 图标
     */
    private String icon;


    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

//    public static Permissions fromDTO(PermissionDTO pd){
//        Permissions ps = new Permissions();
//        BeanUtils.copyProperties(pd,ps);
//        return ps;
//    }


    private String label;  // 对应前端的 label

}
