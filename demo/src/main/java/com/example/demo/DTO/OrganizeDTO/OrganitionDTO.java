package com.example.demo.DTO.OrganizeDTO;

import com.example.demo.Entity.Organization;
import lombok.Data;
import org.springframework.beans.BeanUtils;

@Data
public class OrganitionDTO {

    /**
     * 主键ID
     */

    private Long id;

    /**
     * 负责人
     */
    private String leader;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Boolean status;


    public static OrganitionDTO fromEntity(Organization organization) {
        OrganitionDTO organitionDTO = new OrganitionDTO();
        BeanUtils.copyProperties(organization, organitionDTO);
        return organitionDTO;
    }
}
