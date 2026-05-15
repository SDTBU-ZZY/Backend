package com.oddfar.campus.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oddfar.campus.business.core.constant.CampusConstant;
import com.oddfar.campus.business.domain.entity.ContentEntity;
import com.oddfar.campus.business.domain.vo.ContentRecommendVo;
import com.oddfar.campus.business.mapper.*;
import com.oddfar.campus.business.service.RecommendService;
import com.oddfar.campus.common.core.RedisCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 内容推荐服务实现类
 *
 * 【核心算法思路】
 * 本系统采用"混合推荐"策略，包含两种推荐模式：
 * 1. 通用推荐（所有用户看到的热门内容）：基于互动数据 + 时间衰减计算热度分
 * 2. 个性化推荐（登录用户专属）：在通用推荐基础上叠加用户的分类偏好
 *
 * 【推荐公式】
 * 通用推荐分 = (点赞数×2 + 评论数×3) × 时间衰减系数 × 新鲜度加成
 * 个性化推荐分 = 0.6 × 通用推荐分 + 0.4 × 用户偏好匹配分
 *
 * 【缓存策略】
 * - 通用推荐结果缓存30分钟（所有用户共享同一份缓存）
 * - 个性化推荐结果缓存15分钟（每个用户独立缓存，点赞后自动清除触发重新计算）
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    @Resource
    private ContentMapper contentMapper;          // 内容数据访问层

    @Resource
    private RedisCache redisCache;                // Redis缓存工具，用于缓存推荐结果

    @Resource
    private UserBehaviorMapper userBehaviorMapper; // 用户行为数据访问层（浏览、点赞等记录）

    @Resource
    private ContentHotMapper contentHotMapper;     // 内容热度表数据访问层

    @Resource
    private UserPreferenceMapper userPreferenceMapper; // 用户偏好数据访问层

    /**
     * 获取通用推荐列表（面向所有用户，包括未登录用户）
     *
     * 流程：先查Redis缓存 → 缓存未命中则从数据库计算 → 结果写入缓存
     *
     * @param limit 返回的推荐条数
     * @return 推荐内容列表，按热度分降序排列
     */
    @Override
    public List<ContentRecommendVo> getGeneralRecommendation(int limit) {
        // 第一步：尝试从Redis缓存中获取推荐结果（避免每次请求都重新计算）
        List<ContentRecommendVo> cached = redisCache.getCacheObject(CampusConstant.RECOMMEND_GENERAL_KEY);
        if (cached != null && !cached.isEmpty()) {
            // 缓存命中，直接返回（如果缓存数据多于需要的条数，截取前limit条）
            return cached.size() > limit ? cached.subList(0, limit) : cached;
        }
        // 第二步：缓存未命中，从数据库查询并计算推荐分（SQL中已包含评分计算逻辑）
        List<ContentRecommendVo> result = contentMapper.selectGeneralRecommendation(limit);
        if (result != null && !result.isEmpty()) {
            // 第三步：将计算结果写入Redis缓存，设置30分钟过期时间
            redisCache.setCacheObject(CampusConstant.RECOMMEND_GENERAL_KEY, result,
                    CampusConstant.RECOMMEND_GENERAL_EXPIRATION, TimeUnit.MINUTES);
        }
        return result != null ? result : new ArrayList<>();
    }

    /**
     * 获取个性化推荐列表（面向已登录用户）
     *
     * 【算法流程】
     * 1. 查Redis缓存（每个用户有独立的缓存key）
     * 2. 统计用户在各分类下的点赞数，如果总点赞<3次，退化为通用推荐（数据不足无法建模）
     * 3. 构建用户的"分类偏好画像"：每个分类的点赞占比
     * 4. 从候选池中取50条内容，逐一计算最终推荐分
     * 5. 按分数降序排列，取前limit条返回
     *
     * @param userId 当前登录用户ID
     * @param limit  返回的推荐条数
     * @return 个性化推荐内容列表
     */
    @Override
    public List<ContentRecommendVo> getPersonalizedRecommendation(Long userId, int limit) {
        // 第一步：查询该用户的个性化推荐缓存（key格式：recommend:user:用户ID）
        String userKey = CampusConstant.RECOMMEND_USER_KEY_PREFIX + userId;
        List<ContentRecommendVo> cached = redisCache.getCacheObject(userKey);
        if (cached != null && !cached.isEmpty()) {
            return cached.size() > limit ? cached.subList(0, limit) : cached;
        }

        // 第二步：查询用户在各分类下的点赞次数（用于构建偏好画像）
        // 返回格式：[{categoryId: 1, cnt: 5}, {categoryId: 2, cnt: 3}, ...]
        List<Map<String, Object>> categoryPrefs = contentMapper.selectUserCategoryPreference(userId);
        long totalLikes = 0;
        for (Map<String, Object> pref : categoryPrefs) {
            totalLikes += ((Number) pref.get("cnt")).longValue();
        }
        // 如果用户点赞次数不足3次，说明行为数据太少，无法有效建模，退化为通用推荐
        if (totalLikes < 3) {
            return getGeneralRecommendation(limit);
        }

        // 第三步：构建分类偏好Map
        // key=分类ID，value=该分类点赞数占总点赞数的比例（0~1之间）
        // 例如：用户点赞了10次，其中"表白墙"分类6次，则该分类偏好分=0.6
        Map<Long, Double> categoryScoreMap = new HashMap<>();
        for (Map<String, Object> pref : categoryPrefs) {
            Long categoryId = ((Number) pref.get("categoryId")).longValue();
            long cnt = ((Number) pref.get("cnt")).longValue();
            categoryScoreMap.put(categoryId, (double) cnt / totalLikes);
        }

        // 第四步：获取候选内容池（最近的50条活跃内容作为推荐候选）
        List<ContentRecommendVo> candidates = contentMapper.selectCandidateContent(50);

        // 第五步：为每条候选内容计算最终推荐分
        for (ContentRecommendVo item : candidates) {
            // 计算通用推荐分（基于互动数据和时间衰减）
            double generalScore = calcGeneralScore(item);
            // 计算偏好匹配分（该内容所属分类与用户偏好的匹配程度）
            double preferenceScore = calcPreferenceScore(item, categoryScoreMap);
            // 最终得分 = 60%通用分 + 40%偏好分（兼顾热度和个人兴趣）
            item.setScore(0.6 * generalScore + 0.4 * preferenceScore);
        }

        // 第六步：按推荐分从高到低排序，取前limit条
        List<ContentRecommendVo> result = candidates.stream()
                .sorted(Comparator.comparingDouble(ContentRecommendVo::getScore).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        // 第七步：将结果写入Redis缓存，15分钟过期（用户点赞时会主动清除该缓存）
        if (!result.isEmpty()) {
            redisCache.setCacheObject(userKey, result,
                    CampusConstant.RECOMMEND_USER_EXPIRATION, TimeUnit.MINUTES);
        }
        return result;
    }

    /**
     * 计算通用推荐分（核心评分公式）
     *
     * 公式：score = 互动分 × 时间衰减系数 × 新鲜度加成
     * 其中：
     *   互动分 = 点赞数×2 + 评论数×3（评论权重更高，因为评论代表更深度的参与）
     *   时间衰减 = 1/(1 + 天数×0.1)（发布越久分数越低，第10天衰减到50%）
     *   新鲜度加成 = 发布24小时内×1.5倍（鼓励新内容曝光）
     */
    private double calcGeneralScore(ContentRecommendVo item) {
        // 获取互动数据，防止空指针
        long loveCount = item.getLoveCount() != null ? item.getLoveCount() : 0;
        int commentCount = item.getCommentCount() != null ? item.getCommentCount() : 0;
        // 互动分：点赞权重2，评论权重3
        double interaction = loveCount * 2.0 + commentCount * 3.0;

        // 计算内容发布了多少天
        long daysDiff = 0;
        if (item.getCreateTime() != null) {
            daysDiff = (System.currentTimeMillis() - item.getCreateTime().getTime()) / (1000 * 60 * 60 * 24);
        }
        // 时间衰减函数：随天数增加，分数逐渐降低
        // 第0天=1.0, 第5天≈0.67, 第10天=0.5, 第30天≈0.25
        double decay = 1.0 / (1 + daysDiff * 0.1);

        // 计算发布了多少小时
        long hoursDiff = 0;
        if (item.getCreateTime() != null) {
            hoursDiff = (System.currentTimeMillis() - item.getCreateTime().getTime()) / (1000 * 60 * 60);
        }
        // 24小时内的新内容获得1.5倍加成，鼓励新内容获得初始曝光
        double freshBoost = hoursDiff < 24 ? 1.5 : 1.0;

        return interaction * decay * freshBoost;
    }

    /**
     * 计算偏好匹配分
     *
     * 原理：查看该内容所属的分类在用户偏好中的占比
     * 例如：用户60%的点赞都在"表白墙"分类，那么"表白墙"分类的内容偏好分=0.6
     * 如果内容所属分类用户从未点赞过，偏好分=0
     */
    private double calcPreferenceScore(ContentRecommendVo item,
                                       Map<Long, Double> categoryScoreMap) {
        // 从偏好Map中获取该内容分类的匹配度，未匹配则为0
        double categoryMatch = categoryScoreMap.getOrDefault(item.getCategoryId(), 0.0);

        return categoryMatch;
    }

    /**
     * 获取混合推荐列表（综合多种推荐策略）
     *
     * 【登录用户的推荐策略组合】
     * - 30% 协同过滤推荐：找到与当前用户行为相似的用户，推荐他们喜欢的内容
     * - 30% 基于内容的推荐：推荐用户偏好分类下的内容
     * - 20% 热门推荐：全站热度最高的内容
     * - 20% 新内容推荐：最新发布的内容（保证新内容有曝光机会）
     *
     * 【未登录用户的推荐策略】
     * - 50% 热门推荐 + 50% 新内容推荐（无法个性化，只能推热门和新鲜的）
     *
     * @param userId 用户ID（null表示未登录）
     * @param size   需要返回的总条数
     */
    @Override
    public List<ContentEntity> getRecommendList(Long userId, Integer size) {
        List<ContentEntity> result = new ArrayList<>();

        if (userId != null) {
            // ===== 已登录用户：使用混合推荐策略 =====

            // 30% 协同过滤：基于"相似用户也喜欢"的逻辑
            List<ContentEntity> collaborative = getCollaborativeRecommend(userId, (int) (size * 0.3));
            result.addAll(collaborative);

            // 30% 基于内容：推荐用户偏好分类下的新内容
            List<ContentEntity> contentBased = getContentBasedRecommend(userId, (int) (size * 0.3));
            result.addAll(contentBased);

            // 20% 热门内容：保证用户不会错过全站热点
            List<ContentEntity> hot = getHotContent((int) (size * 0.2));
            result.addAll(hot);

            // 20% 新内容：给新发布的内容曝光机会，避免马太效应
            List<ContentEntity> newContent = getNewContent((int) (size * 0.2));
            result.addAll(newContent);
        } else {
            // ===== 未登录用户：无法个性化，使用通用策略 =====

            // 50% 热门内容
            List<ContentEntity> hot = getHotContent((int) (size * 0.5));
            result.addAll(hot);

            // 50% 新内容
            List<ContentEntity> newContent = getNewContent((int) (size * 0.5));
            result.addAll(newContent);
        }

        // 去重（不同策略可能推荐了相同内容）并限制总数
        return result.stream()
                .distinct()
                .limit(size)
                .collect(Collectors.toList());
    }

    /**
     * 获取热门内容
     * 从热度表中查询得分最高的内容ID，再批量查询内容详情
     */
    @Override
    public List<ContentEntity> getHotContent(Integer size) {
        // 从campus_content_hot表中按热度分降序取前size个内容ID
        List<Long> hotContentIds = contentHotMapper.selectHotContentIds(size);
        if (hotContentIds.isEmpty()) {
            return new ArrayList<>();
        }
        // 根据ID批量查询内容详情
        return contentMapper.selectBatchIds(hotContentIds);
    }

    /**
     * 获取最新发布的内容
     * 按创建时间倒序查询，保证新内容有曝光机会
     */
    @Override
    public List<ContentEntity> getNewContent(Integer size) {
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)       // 未删除的内容
                .orderByDesc(ContentEntity::getCreateTime) // 按发布时间倒序
                .last("LIMIT " + size);                    // 限制返回条数

        return contentMapper.selectList(wrapper);
    }

    /**
     * 协同过滤推荐
     *
     * 原理：找到与当前用户行为相似的用户（比如点赞了相同内容的人），
     * 然后推荐这些相似用户喜欢但当前用户还没看过的内容。
     * 核心思想："和你兴趣相似的人还喜欢这些"
     */
    @Override
    public List<ContentEntity> getCollaborativeRecommend(Long userId, Integer size) {
        // 查找与当前用户行为最相似的10个用户
        List<Long> similarUsers = userBehaviorMapper.selectSimilarUsers(userId, 10);
        if (similarUsers.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询相似用户喜欢的内容（简化实现：取最新内容）
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .orderByDesc(ContentEntity::getCreateTime)
                .last("LIMIT " + size);

        return contentMapper.selectList(wrapper);
    }

    /**
     * 基于内容的推荐
     *
     * 原理：根据用户历史行为分析出偏好的内容分类，
     * 然后推荐这些分类下的新内容。
     * 核心思想："你喜欢这个分类，这个分类还有这些新内容"
     */
    @Override
    public List<ContentEntity> getContentBasedRecommend(Long userId, Integer size) {
        // 获取用户最偏好的前3个分类
        List<Long> preferredCategories = userPreferenceMapper.selectPreferredCategories(userId, 3);
        if (preferredCategories.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询这些偏好分类下的最新内容
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentEntity::getDelFlag, 0)
                .in(ContentEntity::getCategoryId, preferredCategories) // 只查偏好分类
                .orderByDesc(ContentEntity::getCreateTime)
                .last("LIMIT " + size);

        return contentMapper.selectList(wrapper);
    }

    /**
     * 更新内容热度分
     * 当内容被点赞或评论时调用，重新计算该内容的热度得分
     */
    @Override
    public void updateContentHot(Long contentId) {
        contentHotMapper.updateHotScore(contentId);
    }
}
