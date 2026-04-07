package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户行为记录实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_user_behavior")
@EqualsAndHashCode(callSuper = true)
public class UserBehaviorEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 行为主键
     */
    @TableId("behavior_id")
    private Long behaviorId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 行为类型：1浏览,2点赞,3评论,4收藏,5分享
     */
    private Integer behaviorType;

    /**
     * 浏览时长（秒）
     */
    private Integer duration;
}
