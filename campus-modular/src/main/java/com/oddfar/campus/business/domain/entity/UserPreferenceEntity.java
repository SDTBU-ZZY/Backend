package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户偏好实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_user_preference")
@EqualsAndHashCode(callSuper = true)
public class UserPreferenceEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 偏好主键
     */
    @TableId("preference_id")
    private Long preferenceId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 标签ID
     */
    private Long tagId;

    /**
     * 偏好分数
     */
    private BigDecimal preferenceScore;
}
