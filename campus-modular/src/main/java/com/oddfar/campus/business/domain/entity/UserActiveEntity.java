package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户活跃度统计实体
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_user_active")
public class UserActiveEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 统计ID
     */
    @TableId
    private Long activeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 统计日期
     */
    private Date statDate;

    /**
     * 登录次数
     */
    private Integer loginCount;

    /**
     * 发帖数
     */
    private Integer postCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 分享数
     */
    private Integer shareCount;

    /**
     * 活跃时长(分钟)
     */
    private Integer activeDuration;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
