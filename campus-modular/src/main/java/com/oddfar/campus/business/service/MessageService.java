package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.entity.MessageEntity;
import com.oddfar.campus.business.domain.vo.MessageVO;
import com.oddfar.campus.common.domain.PageResult;

import java.util.List;

/**
 * 消息通知服务接口
 *
 * @author zhiyuan
 */
public interface MessageService extends IService<MessageEntity> {

    /**
     * 分页查询用户消息列表
     *
     * @param userId      用户ID
     * @param messageType 消息类型（可选）
     * @param isRead      是否已读（可选）
     * @return 消息列表
     */
    PageResult<MessageVO> getMessageList(Long userId, Integer messageType, Integer isRead);

    /**
     * 查询消息详情
     *
     * @param messageId 消息ID
     * @return 消息详情
     */
    MessageVO getMessageById(Long messageId);

    /**
     * 统计用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    Integer countUnreadMessage(Long userId);

    /**
     * 统计用户各类型未读消息数量
     *
     * @param userId 用户ID
     * @return 各类型未读消息数量
     */
    List<MessageVO> countUnreadByType(Long userId);

    /**
     * 标记消息为已读
     *
     * @param messageId 消息ID
     * @return 是否成功
     */
    boolean markAsRead(Long messageId);

    /**
     * 批量标记消息为已读
     *
     * @param messageIds 消息ID列表
     * @return 是否成功
     */
    boolean batchMarkAsRead(List<Long> messageIds);

    /**
     * 标记所有消息为已读
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAllAsRead(Long userId);

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @return 是否成功
     */
    boolean deleteMessage(Long messageId);

    /**
     * 发送点赞通知
     *
     * @param userId    接收通知的用户ID
     * @param contentId 内容ID
     * @param fromUserId 点赞用户ID
     */
    void sendLikeMessage(Long userId, Long contentId, Long fromUserId);

    /**
     * 发送评论通知
     *
     * @param userId     接收通知的用户ID
     * @param commentId  评论ID
     * @param contentId  内容ID
     * @param fromUserId 评论用户ID
     */
    void sendCommentMessage(Long userId, Long commentId, Long contentId, Long fromUserId);

    /**
     * 发送系统通知
     *
     * @param userId  接收通知的用户ID（null表示全体用户）
     * @param content 通知内容
     */
    void sendSystemMessage(Long userId, String content);

    /**
     * 发送@提醒通知
     *
     * @param userId     被@的用户ID
     * @param commentId  评论ID
     * @param contentId  内容ID
     * @param fromUserId @用户的ID
     */
    void sendAtMessage(Long userId, Long commentId, Long contentId, Long fromUserId);
}
