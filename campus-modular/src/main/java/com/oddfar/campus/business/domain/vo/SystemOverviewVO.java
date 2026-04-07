package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统概览统计VO
 *
 * @author zhiyuan
 */
@Data
public class SystemOverviewVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 总用户数
     */
    private Integer totalUsers;

    /**
     * 今日新增用户
     */
    private Integer todayNewUsers;

    /**
     * 活跃用户数
     */
    private Integer activeUsers;

    /**
     * 总内容数
     */
    private Integer totalContents;

    /**
     * 今日新增内容
     */
    private Integer todayNewContents;

    /**
     * 总评论数
     */
    private Integer totalComments;

    /**
     * 今日新增评论
     */
    private Integer todayNewComments;

    /**
     * 总浏览量
     */
    private Long totalViews;

    /**
     * 总点赞量
     */
    private Long totalLikes;
}
