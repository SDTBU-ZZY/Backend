package com.oddfar.campus.business.mapper;

import com.oddfar.campus.business.domain.entity.MessageEntity;
import com.oddfar.campus.business.domain.vo.MessageVO;
import com.oddfar.campus.common.core.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息通知 Mapper 接口
 *
 * @author zhiyuan
 */
@Mapper
public interface MessageMapper extends BaseMapperX<MessageEntity> {

    /**
     * 查询用户消息列表
     *
     * @param userId      用户ID
     * @param messageType 消息类型（可选）
     * @param isRead      是否已读（可选）
     * @return 消息列表
     */
    List<MessageVO> selectMessageList(@Param("userId") Long userId,
                                      @Param("messageType") Integer messageType,
                                      @Param("isRead") Integer isRead);

    /**
     * 查询消息详情
     *
     * @param messageId 消息ID
     * @return 消息详情
     */
    MessageVO selectMessageById(@Param("messageId") Long messageId);

    /**
     * 统计用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    Integer countUnreadMessage(@Param("userId") Long userId);

    /**
     * 统计用户各类型未读消息数量
     *
     * @param userId 用户ID
     * @return 各类型未读消息数量
     */
    List<MessageVO> countUnreadByType(@Param("userId") Long userId);

    /**
     * 批量标记消息为已读
     *
     * @param messageIds 消息ID列表
     * @return 影响行数
     */
    int batchMarkAsRead(@Param("messageIds") List<Long> messageIds);

    /**
     * 标记用户所有消息为已读
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int markAllAsRead(@Param("userId") Long userId);
}
