package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oddfar.campus.business.core.constant.CampusConstant;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.entity.ContentTagEntity;
import com.oddfar.campus.business.domain.vo.ContentRecommendVo;
import com.oddfar.campus.business.mapper.*;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.business.service.TagService;
import com.oddfar.campus.common.core.RedisCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 内容推荐服务实现
 * 基于热度时间衰减与用户偏好建模的混合推荐算法
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    @Resource
    private ContentMapper contentMapper;

    @Resource
    private RedisCache redisCache;

    @Resource
    private TagService tagService;

    @Resource
    private UserBehaviorMapper userBehaviorMapper;

    @Resource
    private ContentHotMapper contentHotMapper;

    @Resource
    private UserPreferenceMapper userPreferenceMapper;

    @Override
    public List<ContentRecommendVo> getGeneralRecommendation(int limit) {
        // 先查Redis缓存
        List<ContentRecommendVo> cached = redisCache.getCacheObject(CampusConstant.RECOMMEND_GENERAL_KEY);
        if (cached != null && !cached.isEmpty()) {
            return cached.size() > limit ? cached.subList(0, limit) : cached;
        }
        // 未命中，从数据库计算
        List<ContentRecommendVo> result = contentMapper.selectGeneralRecommendation(limit);
        if (result != null && !result.isEmpty()) {
            redisCache.setCacheObject(CampusConstant.RECOMMEND_GENERAL_KEY, result,
                    CampusConstant.RECOMMEND_GENERAL_EXPIRATION, TimeUnit.MINUTES);
        }
        return result != null ? result : new ArrayList<>();
    }

    @Override
    public List<ContentRecommendVo> getPersonalizedRecommendation(Long userId, int limit) {
        // 先查Redis缓存
        String userKey = CampusConstant.RECOMMEND_USER_KEY_PREFIX + userId;
        List<ContentRecommendVo> cached = redisCache.getCacheObject(userKey);
        if (cached != null && !cached.isEmpty()) {
            return cached.size() > limit ? cached.subList(0, limit) : cached;
        }

        // 查用户总点赞数，不足3次退化为通用推荐
        List<Map<String, Object>> categoryPrefs = contentMapper.selectUserCategoryPreference(userId);
        long totalLikes = 0;
        for (Map<String, Object> pref : categoryPrefs) {
            totalLikes += ((Number) pref.get("cnt")).longValue();
        }
        if (totalLikes < 3) {
            return getGeneralRecommendation(limit);
        }

        // 构建分类偏好Map: categoryId -> 点赞占比
        Map<Long, Double> categoryScoreMap = new HashMap<>();
        for (Map<String, Object> pref : categoryPrefs) {
            Long categoryId = ((Number) pref.get("categoryId")).longValue();
            long cnt = ((Number) pref.get("cnt")).longValue();
            categoryScoreMap.put(categoryId, (double) cnt / totalLikes);
        }

        // 获取用户偏好标签集合
        List<Long> preferredTagIds = contentMapper.selectUserPreferredTagIds(userId);
        Set<Long> preferredTagSet = new HashSet<>(preferredTagIds);

        // 获取候选内容池（50条）
        List<ContentRecommendVo> candidates = contentMapper.selectCandidateContent(50);

        // 获取候选内容的标签信息，用于标签匹配
        List<Long> candidateIds = candidates.stream()
                .map(ContentRecommendVo::getContentId).collect(Collectors.toList());
        Map<Long, List<Long>> contentTagMap = new HashMap<>();
        if (!candidateIds.isEmpty()) {
            List<ContentTagEntity> contentTags = tagService.getTagListByContentIds(candidateIds);
            contentTagMap = contentTags.stream().collect(Collectors.groupingBy(
                    ContentTagEntity::getContentId,
                    Collectors.mapping(ContentTagEntity::getTagId, Collectors.toList())
            ));
        }

        // 计算每条内容的最终推荐分
        for (ContentRecommendVo item : candidates) {
            // 通用推荐分
            double generalScore = calcGeneralScore(item);
            // 偏好匹配分
            List<Long> itemTags = contentTagMap.getOrDefault(item.getContentId(), Collections.emptyList());
            double preferenceScore = calcPreferenceScore(item, categoryScoreMap, preferredTagSet, itemTags);
            // 最终分 = 0.6 * 通用分 + 0.4 * 偏好分
            item.setScore(0.6 * generalScore + 0.4 * preferenceScore);
        }

        // 排序取top N
        List<ContentRecommendVo> result = candidates.stream()
                .sorted(Comparator.comparingDouble(ContentRecommendVo::getScore).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        if (!result.isEmpty()) {
            redisCache.setCacheObject(userKey, result,
                    CampusConstant.RECOMMEND_USER_EXPIRATION, TimeUnit.MINUTES);
        }
        return result;
    }

    /**
     * 计算通用推荐分
     */
    private double calcGeneralScore(ContentRecommendVo item) {
        long loveCount = item.getLoveCount() != null ? item.getLoveCount() : 0;
        int commentCount = item.getCommentCount() != null ? item.getCommentCount() : 0;
        double interaction = loveCount * 2.0 + commentCount * 3.0;

        // 时间衰减
        long daysDiff = 0;
        if (item.getCreateTime() != null) {
            daysDiff = (System.currentTimeMillis() - item.getCreateTime().getTime()) / (1000 * 60 * 60 * 24);
        }
        double decay = 1.0 / (1 + daysDiff * 0.1);

        // 24小时内新内容加成
        long hoursDiff = 0;
        if (item.getCreateTime() != null) {
            hoursDiff = (System.currentTimeMillis() - item.getCreateTime().getTime()) / (1000 * 60 * 60);
        }
        double freshBoost = hoursDiff < 24 ? 1.5 : 1.0;

        return interaction * decay * freshBoost;
    }

    /**
     * 计算偏好匹配分
     */
    private double calcPreferenceScore(ContentRecommendVo item,
                                       Map<Long, Double> categoryScoreMap,
                                       Set<Long> preferredTagSet,
                                       List<Long> itemTagIds) {
        // 分类匹配度 = 用户在该分类的点赞数 / 用户总点赞数
        double categoryMatch = categoryScoreMap.getOrDefault(item.getCategoryId(), 0.0);

        // 标签匹配度 = 内容标签与用户偏好标签的交集数 / 内容标签总数
        double tagMatch = 0.0;
        if (itemTagIds != null && !itemTagIds.isEmpty()) {
            long intersection = itemTagIds.stream().filter(preferredTagSet::contains).count();
            tagMatch = (double) intersection / itemTagIds.size();
        }

        return (categoryMatch + tagMatch) / 2.0;
    }

    @Override
    public List<ContentEntity> getRecommendList(Long userId, Integer size) {
        List<ContentEntity> result = new ArrayList<>();

        // 如果用户已登录，使用混合推荐策略
        if (userId != null) {
            // 30% 协同过滤推荐
            List<ContentEntity> collaborative = getCollaborativeRecommend(userId, (int) (size * 0.3));
            result.addAll(collaborative);

            // 30% 基于内容的推荐
            List<ContentEntity> contentBased = getContentBasedRecommend(userId, (int) (size * 0.3));
            result.addAll(contentBased);

            // 20% 热门推荐
            List<ContentEntity> hot = getHotContent((int) (size * 0.2));
            result.addAll(hot);

            // 20% 新内容推荐
            List<ContentEntity> newContent = getNewContent((int) (size * 0.2));
            result.addAll(newContent);
        } else {
            // 未登录用户，使用通用推荐
            // 50% 热门推荐
            List<ContentEntity> hot = getHotContent((int) (size * 0.5));
            result.addAll(hot);

            // 50% 新内容推荐
            List<ContentEntity> newContent = getNewContent((int) (size * 0.5));
            result.addAll(newContent);
        }

        // 去重并限制数量
        return result.stream()
                .distinct()
                .limit(size)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContentEntity> getHotContent(Integer size) {
        // 获取热门内容ID列表
        List<Long> hotContentIds = contentHotMapper.selectHotContentIds(size);
        if (hotContentIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询内容详情
        return contentMapper.selectBatchIds(hotContentIds);
    }

    @Override
    public List<ContentEntity> getNewContent(Integer size) {
        // 查询最新发布的内容
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .orderByDesc(ContentEntity::getCreateTime)
                .last("LIMIT " + size);

        return contentMapper.selectList(wrapper);
    }

    @Override
    public List<ContentEntity> getCollaborativeRecommend(Long userId, Integer size) {
        // 获取相似用户
        List<Long> similarUsers = userBehaviorMapper.selectSimilarUsers(userId, 10);
        if (similarUsers.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取相似用户喜欢但当前用户未浏览的内容
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .orderByDesc(ContentEntity::getCreateTime)
                .last("LIMIT " + size);

        return contentMapper.selectList(wrapper);
    }

    @Override
    public List<ContentEntity> getContentBasedRecommend(Long userId, Integer size) {
        // 获取用户偏好的分类
        List<Long> preferredCategories = userPreferenceMapper.selectPreferredCategories(userId, 3);
        if (preferredCategories.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询这些分类下的内容
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .in(ContentEntity::getCategoryId, preferredCategories)
                .orderByDesc(ContentEntity::getCreateTime)
                .last("LIMIT " + size);

        return contentMapper.selectList(wrapper);
    }

    @Override
    public void updateContentHot(Long contentId) {
        contentHotMapper.updateHotScore(contentId);
    }
}
