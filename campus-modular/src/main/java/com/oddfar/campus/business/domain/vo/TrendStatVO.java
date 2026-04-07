package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 趋势统计VO
 *
 * @author zhiyuan
 */
@Data
public class TrendStatVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 日期
     */
    private String date;

    /**
     * 用户数
     */
    private Integer userCount;

    /**
     * 内容数
     */
    private Integer contentCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞量
     */
    private Integer likeCount;
}
