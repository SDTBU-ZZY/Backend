package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户消息通知配置实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_message_config")
@EqualsAndHashCode(callSuper = true)
public class MessageConfigEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 配置主键
     */
    @TableId("config_id")
    private Long configId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 点赞通知：0关闭,1开启
     */
    private Integer likeNotify;

    /**
     * 评论通知：0关闭,1开启
     */
    private Integer commentNotify;

    /**
     * 关注通知：0关闭,1开启
     */
    private Integer followNotify;

    /**
     * 系统通知：0关闭,1开启
     */
    private Integer systemNotify;

    /**
     * @提醒通知：0关闭,1开启
     */
    private Integer atNotify;
}
