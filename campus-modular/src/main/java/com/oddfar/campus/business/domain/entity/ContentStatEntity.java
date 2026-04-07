package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 内容统计实体
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_content_stat")
public class ContentStatEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 统计ID
     */
    @TableId
    private Long statId;

    /**
     * 统计日期
     */
    private Date statDate;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 内容总数
     */
    private Integer totalCount;

    /**
     * 新增数量
     */
    private Integer newCount;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞量
     */
    private Integer likeCount;

    /**
     * 评论量
     */
    private Integer commentCount;

    /**
     * 分享量
     */
    private Integer shareCount;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
