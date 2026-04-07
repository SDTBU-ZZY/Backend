package com.oddfar.campus.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oddfar.campus.business.domain.entity.MessageConfigEntity;

/**
 * 消息配置服务接口
 *
 * @author zhiyuan
 */
public interface MessageConfigService extends IService<MessageConfigEntity> {

    /**
     * 获取用户消息配置
     *
     * @param userId 用户ID
     * @return 消息配置
     */
    MessageConfigEntity getConfigByUserId(Long userId);

    /**
     * 更新用户消息配置
     *
     * @param config 消息配置
     * @return 是否成功
     */
    boolean updateConfig(MessageConfigEntity config);

    /**
     * 初始化用户消息配置（注册时调用）
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean initConfig(Long userId);

    /**
     * 检查是否允许发送该类型消息
     *
     * @param userId      用户ID
     * @param messageType 消息类型
     * @return 是否允许
     */
    boolean isNotifyEnabled(Long userId, Integer messageType);
}
