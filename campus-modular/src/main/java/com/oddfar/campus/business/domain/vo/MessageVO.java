package com.oddfar.campus.business.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 消息通知VO
 *
 * @author zhiyuan
 */
@Data
public class MessageVO {

    /**
     * 消息主键
     */
    private Long messageId;

    /**
     * 接收消息的用户ID
     */
    private Long userId;

    /**
     * 发送消息的用户ID
     */
    private Long fromUserId;

    /**
     * 发送者用户名
     */
    private String fromUserName;

    /**
     * 发送者头像
     */
    private String fromUserAvatar;

    /**
     * 消息类型：1点赞,2评论,3关注,4系统通知,5@提醒
     */
    private Integer messageType;

    /**
     * 消息类型描述
     */
    private String messageTypeDesc;

    /**
     * 关联的内容ID
     */
    private Long contentId;

    /**
     * 内容摘要
     */
    private String contentSummary;

    /**
     * 关联的评论ID
     */
    private Long commentId;

    /**
     * 评论内容
     */
    private String commentContent;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
