package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.entity.UserBehaviorEntity;
import com.oddfar.campus.business.enums.BehaviorTypeEnum;
import com.oddfar.campus.business.mapper.ContentMapper;
import com.oddfar.campus.business.mapper.UserBehaviorMapper;
import com.oddfar.campus.business.mapper.UserPreferenceMapper;
import com.oddfar.campus.business.service.UserBehaviorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 用户行为服务实现类
 *
 * @author zhiyuan
 */
@Service
public class UserBehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehaviorEntity>
        implements UserBehaviorService {

    @Resource
    private UserBehaviorMapper userBehaviorMapper;

    @Resource
    private UserPreferenceMapper userPreferenceMapper;

    @Resource
    private ContentMapper contentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordBehavior(Long userId, Long contentId, Integer behaviorType, Integer duration) {
        // 创建行为记录
        UserBehaviorEntity behavior = new UserBehaviorEntity();
        behavior.setBehaviorId(IdWorker.getId());
        behavior.setUserId(userId);
        behavior.setContentId(contentId);
        behavior.setBehaviorType(behaviorType);
        behavior.setDuration(duration);

        // 保存行为记录
        this.save(behavior);

        // 更新用户偏好
        updateUserPreference(userId, contentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserPreference(Long userId, Long contentId) {
        // 获取内容信息
        ContentEntity content = contentMapper.selectById(contentId);
        if (content == null || content.getCategoryId() == null) {
            return;
        }

        // 根据行为类型计算偏好分数
        // 浏览+1, 点赞+3, 评论+5, 收藏+8, 分享+10
        Double score = 1.0;

        // 更新用户偏好
        userPreferenceMapper.updatePreferenceScore(userId, content.getCategoryId(), score);
    }
}
