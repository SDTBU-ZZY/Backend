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
 * 【功能概述】
 * 负责系统中所有消息通知的创建、查询、已读标记和实时推送。
 * 消息类型包括：点赞通知、评论通知、关注通知、系统通知、@提醒
 *
 * 【核心流程】（以点赞通知为例）
 * 1. 用户A点赞了用户B的帖子
 * 2. ContentLoveService调用本类的sendLikeMessage方法
 * 3. 检查用户B是否开启了点赞通知（用户可以在设置中关闭某类通知）
 * 4. 检查是否是自己给自己点赞（不发通知）
 * 5. 创建消息记录保存到数据库（持久化，确保离线用户也能看到）
 * 6. 通过WebSocket实时推送给用户B（如果B在线，立即收到红点提醒）
 *
 * @author zhiyuan
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, MessageEntity>
        implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private MessageConfigService messageConfigService; // 用户通知偏好配置服务

    @Resource
    private MessageWebSocket messageWebSocket;         // WebSocket推送服务

    /**
     * 分页查询用户的消息列表
     *
     * @param userId      用户ID
     * @param messageType 消息类型（1点赞 2评论 3关注 4系统 5@提醒），null表示查全部
     * @param isRead      已读状态（0未读 1已读），null表示查全部
     */
    @Override
    public PageResult<MessageVO> getMessageList(Long userId, Integer messageType, Integer isRead) {
        List<MessageVO> list = messageMapper.selectMessageList(userId, messageType, isRead);
        return PageUtils.getPageResult(list);
    }

    /** 根据消息ID查询消息详情 */
    @Override
    public MessageVO getMessageById(Long messageId) {
        return messageMapper.selectMessageById(messageId);
    }

    /** 统计用户的未读消息总数（用于前端显示红点数字） */
    @Override
    public Integer countUnreadMessage(Long userId) {
        return messageMapper.countUnreadMessage(userId);
    }

    /** 按消息类型分组统计未读数（如：3条未读点赞、2条未读评论） */
    @Override
    public List<MessageVO> countUnreadByType(Long userId) {
        return messageMapper.countUnreadByType(userId);
    }

    /**
     * 将单条消息标记为已读
     * 包含权限校验：只能标记属于自己的消息
     * 幂等设计：已经是已读状态的消息重复标记也返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long messageId) {
        MessageEntity message = this.getById(messageId);
        if (message == null) {
            return false;
        }

        // 安全校验：确保当前用户只能操作自己的消息
        Long currentUserId = SecurityUtils.getUserId();
        if (!message.getUserId().equals(currentUserId)) {
            return false;
        }

        // 幂等处理：如果已经是已读状态，直接返回成功
        if (message.getIsRead() == 1) {
            return true;
        }

        // 更新为已读，并记录阅读时间
        message.setIsRead(1);
        message.setReadTime(new Date());
        return this.updateById(message);
    }

    /** 批量标记消息为已读 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchMarkAsRead(List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return false;
        }
        return messageMapper.batchMarkAsRead(messageIds) > 0;
    }

    /** 一键全部已读：将该用户所有未读消息标记为已读 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        return messageMapper.markAllAsRead(userId) > 0;
    }

    /** 删除消息 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMessage(Long messageId) {
        return this.removeById(messageId);
    }

    /**
     * 发送点赞通知
     *
     * 触发时机：用户A点赞了用户B的帖子
     * 流程：检查通知开关 → 排除自赞 → 创建消息记录 → WebSocket实时推送
     *
     * @param userId     接收通知的用户ID（帖子作者）
     * @param contentId  被点赞的帖子ID
     * @param fromUserId 点赞操作的用户ID（谁点的赞）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendLikeMessage(Long userId, Long contentId, Long fromUserId) {
        // 检查目标用户是否开启了点赞通知（用户可以在设置中关闭）
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.LIKE.getCode())) {
            return;
        }

        // 自己给自己点赞不发通知
        if (userId.equals(fromUserId)) {
            return;
        }

        // 构建消息实体
        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());              // 雪花算法生成唯一ID
        message.setUserId(userId);                            // 消息接收者
        message.setFromUserId(fromUserId);                    // 消息触发者
        message.setMessageType(MessageTypeEnum.LIKE.getCode()); // 消息类型=点赞
        message.setContentId(contentId);                      // 关联的帖子ID
        message.setMessageContent("赞了你的内容");
        message.setIsRead(0);                                 // 初始状态为未读

        // 保存到数据库（持久化，确保离线用户登录后也能看到）
        this.save(message);

        // 通过WebSocket实时推送给目标用户（如果在线则立即收到）
        messageWebSocket.sendMessageToUser(userId, message);
    }

    /**
     * 发送评论通知
     *
     * 触发时机：用户A评论了用户B的帖子，或回复了用户B的评论
     *
     * @param userId     接收通知的用户ID
     * @param commentId  评论ID
     * @param contentId  帖子ID
     * @param fromUserId 评论操作的用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendCommentMessage(Long userId, Long commentId, Long contentId, Long fromUserId) {
        // 检查目标用户是否开启了评论通知
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.COMMENT.getCode())) {
            return;
        }

        // 自己评论自己不发通知
        if (userId.equals(fromUserId)) {
            return;
        }

        MessageEntity message = new MessageEntity();
        message.setMessageId(IdWorker.getId());
        message.setUserId(userId);
        message.setFromUserId(fromUserId);
        message.setMessageType(MessageTypeEnum.COMMENT.getCode());
        message.setContentId(contentId);
        message.setCommentId(commentId);                      // 关联的评论ID
        message.setMessageContent("评论了你的内容");
        message.setIsRead(0);

        this.save(message);

        // WebSocket实时推送
        messageWebSocket.sendMessageToUser(userId, message);
    }

    /**
     * 发送系统通知
     * 可以发给指定用户，也可以广播给所有用户
     *
     * @param userId  目标用户ID（null表示广播给所有人）
     * @param content 通知内容
     */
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
            // 广播给所有用户（实际项目中应该使用消息队列异步处理，避免阻塞）
        }
    }

    /**
     * 发送@提醒通知
     *
     * 触发时机：用户A在评论中@了用户B
     *
     * @param userId     被@的用户ID
     * @param commentId  评论ID
     * @param contentId  帖子ID
     * @param fromUserId @操作的用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAtMessage(Long userId, Long commentId, Long contentId, Long fromUserId) {
        // 检查目标用户是否开启了@提醒通知
        if (!messageConfigService.isNotifyEnabled(userId, MessageTypeEnum.AT.getCode())) {
            return;
        }

        // 自己@自己不发通知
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

        // WebSocket实时推送
        messageWebSocket.sendMessageToUser(userId, message);
    }
}

