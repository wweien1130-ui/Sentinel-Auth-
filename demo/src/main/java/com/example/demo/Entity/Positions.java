package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 职位表
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("positions")
public class Positions implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 职位ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 职位名称
     */
    private String name;

    /**
     * 职位编码
     */
    private String code;

    /**
     * 职级
     */
    private String level;


    @TableField(exist = false)
    private String deptName;


    /**
     * 职位级别
     * **/
   @TableField("level_type")
    private String levelType;

    /**
     * 职位描述
     */
    private String description;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 最大人数限制，0表示无限制
     */
    private Integer maxPersonnel;


    /**
     * 编制人数
     * **/
    @TableField("head_count")
    private Integer headcount;

    /**
     * 当前人数
     * **/

    @TableField("current_count")
    private Integer currentCount;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 更新人ID
     */
    private Long updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;





}
