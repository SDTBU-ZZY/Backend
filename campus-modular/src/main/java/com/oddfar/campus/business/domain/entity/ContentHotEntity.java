package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 内容热度实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_content_hot")
@EqualsAndHashCode(callSuper = true)
public class ContentHotEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 热度主键
     */
    @TableId("hot_id")
    private Long hotId;

    /**
     * 内容ID
     */
    private Long contentId;

    /**
     * 热度分数
     */
    private BigDecimal hotScore;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 分享数
     */
    private Integer shareCount;

    /**
     * 收藏数
     */
    private Integer collectCount;
}
