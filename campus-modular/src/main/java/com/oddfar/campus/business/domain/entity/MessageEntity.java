package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 消息通知实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_message")
@EqualsAndHashCode(callSuper = true)
public class MessageEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 消息主键
     */
    @TableId("message_id")
    private Long messageId;

    /**
     * 接收消息的用户ID
     */
    private Long userId;

    /**
     * 发送消息的用户ID（系统消息为NULL）
     */
    private Long fromUserId;

    /**
     * 消息类型：1点赞,2评论,3关注,4系统通知,5@提醒
     */
    private Integer messageType;

    /**
     * 关联的内容ID
     */
    private Long contentId;

    /**
     * 关联的评论ID
     */
    private Long commentId;

    /**
     * 消息内容
     */
    private String messageContent;

    /**
     * 是否已读：0未读,1已读
     */
    private Integer isRead;

    /**
     * 阅读时间
     */
    private Date readTime;
}
