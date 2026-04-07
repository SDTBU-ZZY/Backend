package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户活跃度排行VO
 *
 * @author zhiyuan
 */
@Data
public class UserActiveRankVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 头像
     */
    private String avatar;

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
     * 活跃分数
     */
    private Integer activeScore;
}
