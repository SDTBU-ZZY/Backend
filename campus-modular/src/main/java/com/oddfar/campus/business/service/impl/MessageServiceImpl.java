package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.entity.MessageEntity;
import com.oddfar.campus.business.domain.vo.MessageVO;
import com.oddfar.campus.business.enums.MessageTypeEnum;
import com.oddfar.campus.business.mapper.MessageMapper;
import com.oddfar.campus.business.service.MessageConfigService;
import com.oddfar.campus.business.service.MessageService;
import com.oddfar.campus.business.websocket.MessageWebSocket;
import com.oddfar.campus.common.core.page.PageUtils;
import com.oddfar.campus.common.domain.PageResult;
import com.oddfar.campus.common.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 消息通知服务实现类
 *
 * @author zhiyuan
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, MessageEntity>
        implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private MessageConfigService messageConfigService;

    @Resource
    private MessageWebSocket messageWebSocket;

    @Override
    public PageResult<MessageVO> getMessageList(Long userId, Integer messageType, Integer isRead) {
        List<MessageVO> list = messageMapper.selectMessageList(userId, messageType, isRead);
        return PageUtils.getPageResult(list);
    }

    @Override
    public MessageVO getMessageById(Long messageId) {
        return messageMapper.selectMessageById(messageId);
    }

    @Override
    public Integer countUnreadMessage(Long userId) {
        return messageMapper.countUnreadMessage(userId);
    }

    @Override
    public List<MessageVO> countUnreadByType(Long userId) {
        return messageMapper.countUnreadByType(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long messageId) {
        MessageEntity message = this.getById(messageId);
        if (message == null) {
            return false;
        }

        // 检查消息是否属于当前用户
        Long currentUserId = SecurityUtils.getUserId();
        if (!message.getUserId().equals(currentUserId)) {
            return false;
        }

        // 如果已经是已读状态，也返回 true（幂等操作）
        if (message.getIsRead() == 1) {
            return true;
        }

        message.setIsRead(1);
        message.setReadTime(new Date());
        return this.updateById(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchMarkAsRead(List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return false;
        }
        return messageMapper.batchMarkAsRead(messageIds) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        return messageMapper.markAllAsRead(userId) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMessage(Long messageId) {
        return this.removeById(messageId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendLikeMessage(Long userId, Long contentId, Long fromUserId) {
        // 检查是否允许发送点赞通知
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.LIKE.getCode())) {
            return;
        }

        // 不给自己发送通知
        if (userId.equals(fromUserId)) {
            return;
        }

        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());
        message.setUserId(userId);
        message.setFromUserId(fromUserId);
        message.setMessageType(MessageTypeEnum.LIKE.getCode());
        message.setContentId(contentId);
        message.setMessageContent("赞了你的内容");
        message.setIsRead(0);

        this.save(message);

        // WebSocket 推送
        messageWebSocket.sendMessageToUser(userId, message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCommentMessage(Long userId, Long commentId, Long contentId, Long fromUserId) {
        // 检查是否允许发送评论通知
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.COMMENT.getCode())) {
            return;
        }

        // 不给自己发送通知
        if (userId.equals(fromUserId)) {
            return;
        }

        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());
        message.setUserId(userId);
        message.setFromUserId(fromUserId);
        message.setMessageType(MessageTypeEnum.COMMENT.getCode());
        message.setContentId(contentId);
        message.setCommentId(commentId);
        message.setMessageContent("评论了你的内容");
        message.setIsRead(0);

        this.save(message);

        // WebSocket 推送
        messageWebSocket.sendMessageToUser(userId, message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendSystemMessage(Long userId, String content) {
        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());
        message.setMessageType(MessageTypeEnum.SYSTEM.getCode());
        message.setMessageContent(content);
        message.setIsRead(0);

        if (userId != null) {
            // 发送给指定用户
            message.setUserId(userId);
            this.save(message);
            messageWebSocket.sendMessageToUser(userId, message);
        } else {
            // 发送给所有用户（这里需要查询所有用户ID，暂时省略）
            // 实际项目中应该使用消息队列异步处理
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAtMessage(Long userId, Long commentId, Long contentId, Long fromUserId) {
        // 检查是否允许发送@提醒通知
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.AT.getCode())) {
            return;
        }

        // 不给自己发送通知
        if (userId.equals(fromUserId)) {
            return;
        }

        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());
        message.setUserId(userId);
        message.setFromUserId(fromUserId);
        message.setMessageType(MessageTypeEnum.AT.getCode());
        message.setContentId(contentId);
        message.setCommentId(commentId);
        message.setMessageContent("在评论中@了你");
        message.setIsRead(0);

        this.save(message);

        // WebSocket 推送
        messageWebSocket.sendMessageToUser(userId, message);
    }
}

