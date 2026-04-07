package com.oddfar.campus.business.service;

import com.oddfar.campus.business.domain.entity.UserBehaviorEntity;

/**
 * 用户行为服务接口
 *
 * @author zhiyuan
 */
public interface UserBehaviorService {

    /**
     * 记录用户行为
     *
     * @param userId       用户ID
     * @param contentId    内容ID
     * @param behaviorType 行为类型
     * @param duration     浏览时长（可选）
     */
    void recordBehavior(Long userId, Long contentId, Integer behaviorType, Integer duration);

    /**
     * 更新用户偏好
     *
     * @param userId    用户ID
     * @param contentId 内容ID
     */
    void updateUserPreference(Long userId, Long contentId);
}
