package com.oddfar.campus.business.service;

import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.ContentRecommendVo;

import java.util.List;

/**
 * 内容推荐服务接口
 *
 * @author zhiyuan
 */
public interface RecommendService {

    /**
     * 获取推荐内容列表（综合推荐）
     *
     * @param userId 用户ID
     * @param size   推荐数量
     * @return 推荐内容列表
     */
    List<ContentEntity> getRecommendList(Long userId, Integer size);

    /**
     * 通用推荐（未登录/新用户）
     */
    List<ContentRecommendVo> getGeneralRecommendation(int limit);

    /**
     * 个性化推荐（已登录用户）
     */
    List<ContentRecommendVo> getPersonalizedRecommendation(Long userId, int limit);

    /**
     * 获取热门内容
     *
     * @param size 数量
     * @return 热门内容列表
     */
    List<ContentEntity> getHotContent(Integer size);

    /**
     * 获取新内容
     *
     * @param size 数量
     * @return 新内容列表
     */
    List<ContentEntity> getNewContent(Integer size);

    /**
     * 基于协同过滤的推荐
     *
     * @param userId 用户ID
     * @param size   数量
     * @return 推荐内容列表
     */
    List<ContentEntity> getCollaborativeRecommend(Long userId, Integer size);

    /**
     * 基于内容的推荐
     *
     * @param userId 用户ID
     * @param size   数量
     * @return 推荐内容列表
     */
    List<ContentEntity> getContentBasedRecommend(Long userId, Integer size);

    /**
     * 更新内容热度
     *
     * @param contentId 内容ID
     */
    void updateContentHot(Long contentId);
}
