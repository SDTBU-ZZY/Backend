package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类统计VO
 *
 * @author zhiyuan
 */
@Data
public class CategoryStatVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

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
}
