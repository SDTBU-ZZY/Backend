package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 分类统计实体
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_category_stat")
public class CategoryStatEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 统计ID
     */
    @TableId
    private Long statId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 统计日期
     */
    private Date statDate;

    /**
     * 内容数量
     */
    private Integer contentCount;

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
     * 参与用户数
     */
    private Integer userCount;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
