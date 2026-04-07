package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.entity.MessageConfigEntity;
import com.oddfar.campus.business.enums.MessageTypeEnum;
import com.oddfar.campus.business.mapper.MessageConfigMapper;
import com.oddfar.campus.business.service.MessageConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 消息配置服务实现类
 *
 * @author zhiyuan
 */
@Service
public class MessageConfigServiceImpl extends ServiceImpl<MessageConfigMapper, MessageConfigEntity>
        implements MessageConfigService {

    @Resource
    private MessageConfigMapper messageConfigMapper;

    @Override
    public MessageConfigEntity getConfigByUserId(Long userId) {
        MessageConfigEntity config = messageConfigMapper.selectByUserId(userId);
        if (config == null) {
            // 如果没有配置，初始化默认配置
            initConfig(userId);
            config = messageConfigMapper.selectByUserId(userId);
        }
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfig(MessageConfigEntity config) {
        return this.updateById(config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean initConfig(Long userId) {
        // 检查是否已存在配置
        MessageConfigEntity existConfig = messageConfigMapper.selectByUserId(userId);
        if (existConfig != null) {
            return true;
        }

        // 创建默认配置（全部开启）
        MessageConfigEntity config = new MessageConfigEntity();
        config.setConfigId(IdWorker.getId());
        config.setUserId(userId);
        config.setLikeNotify(1);
        config.setCommentNotify(1);
        config.setFollowNotify(1);
        config.setSystemNotify(1);
        config.setAtNotify(1);

        return this.save(config);
    }

    @Override
    public boolean isNotifyEnabled(Long userId, Integer messageType) {
        MessageConfigEntity config = getConfigByUserId(userId);
        if (config == null) {
            return true; // 默认允许
        }

        MessageTypeEnum typeEnum = MessageTypeEnum.getByCode(messageType);
        if (typeEnum == null) {
            return false;
        }

        switch (typeEnum) {
            case LIKE:
                return config.getLikeNotify() == 1;
            case COMMENT:
                return config.getCommentNotify() == 1;
            case FOLLOW:
                return config.getFollowNotify() == 1;
            case SYSTEM:
                return config.getSystemNotify() == 1;
            case AT:
                return config.getAtNotify() == 1;
            default:
                return false;
        }
    }
}
