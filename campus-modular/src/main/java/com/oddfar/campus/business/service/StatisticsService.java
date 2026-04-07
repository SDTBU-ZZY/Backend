package com.oddfar.campus.business.service;

import com.oddfar.campus.business.domain.vo.CategoryStatVO;
import com.oddfar.campus.business.domain.vo.SystemOverviewVO;
import com.oddfar.campus.business.domain.vo.TrendStatVO;
import com.oddfar.campus.business.domain.vo.UserActiveRankVO;

import java.util.Date;
import java.util.List;

/**
 * 统计分析服务接口
 *
 * @author zhiyuan
 */
public interface StatisticsService {

    /**
     * 获取系统概览统计
     *
     * @return 系统概览统计
     */
    SystemOverviewVO getSystemOverview();

    /**
     * 获取趋势统计
     *
     * @param days 天数
     * @return 趋势统计列表
     */
    List<TrendStatVO> getTrendStat(Integer days);

    /**
     * 获取分类统计
     *
     * @param days 天数
     * @return 分类统计列表
     */
    List<CategoryStatVO> getCategoryStat(Integer days);

    /**
     * 获取用户活跃度排行
     *
     * @param days  天数
     * @param limit 数量限制
     * @return 用户活跃度排行列表
     */
    List<UserActiveRankVO> getUserActiveRank(Integer days, Integer limit);

    /**
     * 统计每日数据（定时任务调用）
     */
    void statDailyData();

    /**
     * 更新用户活跃度
     *
     * @param userId       用户ID
     * @param postCount    发帖数增量
     * @param commentCount 评论数增量
     * @param likeCount    点赞数增量
     */
    void updateUserActive(Long userId, Integer postCount, Integer commentCount, Integer likeCount);
}
