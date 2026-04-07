package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统统计实体
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_system_stat")
public class SystemStatEntity implements Serializable {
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
     * 总用户数
     */
    private Integer totalUsers;

    /**
     * 新增用户数
     */
    private Integer newUsers;

    /**
     * 活跃用户数
     */
    private Integer activeUsers;

    /**
     * 总内容数
     */
    private Integer totalContents;

    /**
     * 新增内容数
     */
    private Integer newContents;

    /**
     * 总评论数
     */
    private Integer totalComments;

    /**
     * 新增评论数
     */
    private Integer newComments;

    /**
     * 总浏览量
     */
    private Long totalViews;

    /**
     * 总点赞量
     */
    private Long totalLikes;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
