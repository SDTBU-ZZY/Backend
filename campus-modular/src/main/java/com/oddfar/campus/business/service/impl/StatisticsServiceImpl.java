package com.oddfar.campus.business.service.impl;

import com.oddfar.campus.business.domain.vo.CategoryStatVO;
import com.oddfar.campus.business.domain.vo.SystemOverviewVO;
import com.oddfar.campus.business.domain.vo.TrendStatVO;
import com.oddfar.campus.business.domain.vo.UserActiveRankVO;
import com.oddfar.campus.business.mapper.CategoryStatMapper;
import com.oddfar.campus.business.mapper.SystemStatMapper;
import com.oddfar.campus.business.mapper.UserActiveMapper;
import com.oddfar.campus.business.service.StatisticsService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 统计分析服务实现类
 *
 * 【功能概述】
 * 为管理后台提供数据统计能力，包括：
 * 1. 系统概览：总帖子数、总用户数、总评论数、总点赞数
 * 2. 趋势统计：按天统计新增用户、帖子、评论的变化趋势（折线图数据）
 * 3. 分类统计：各分类下的帖子数量分布（饼图数据）
 * 4. 用户活跃度排行：按发帖、评论、点赞综合计算活跃度排名
 *
 * 【数据来源】
 * - campus_stats_daily：每日统计快照表（由定时任务或手动触发生成）
 * - campus_category_stats：分类维度统计表
 * - campus_user_active_log：用户活跃度日志表
 *
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Resource
    private SystemStatMapper systemStatMapper;     // 系统级统计数据访问

    @Resource
    private CategoryStatMapper categoryStatMapper; // 分类维度统计数据访问

    @Resource
    private UserActiveMapper userActiveMapper;     // 用户活跃度数据访问

    /**
     * 获取系统概览数据
     * 返回：总帖子数、总用户数、总评论数、总点赞数
     * 用于管理后台首页的四个数字卡片展示
     */
    @Override
    public SystemOverviewVO getSystemOverview() {
        return systemStatMapper.getSystemOverview();
    }

    /**
     * 获取趋势统计数据
     * 返回最近N天每天的新增用户数、新增帖子数、新增评论数
     * 用于管理后台的折线图展示
     *
     * @param days 查询天数（7天/15天/30天）
     */
    @Override
    public List<TrendStatVO> getTrendStat(Integer days) {
        Date endDate = new Date();              // 结束日期=今天
        Date startDate = getDateBefore(days);   // 开始日期=N天前
        return systemStatMapper.getTrendStat(startDate, endDate);
    }

    /**
     * 获取分类统计数据
     * 返回各分类下的帖子数量
     * 用于管理后台的饼图展示
     *
     * @param days 统计时间范围
     */
    @Override
    public List<CategoryStatVO> getCategoryStat(Integer days) {
        Date endDate = new Date();
        Date startDate = getDateBefore(days);
        return categoryStatMapper.getCategoryStat(startDate, endDate);
    }

    /**
     * 获取用户活跃度排行榜
     * 综合发帖数、评论数、点赞数计算活跃度得分，返回Top N用户
     *
     * @param days  统计时间范围
     * @param limit 返回的排行条数（默认10）
     */
    @Override
    public List<UserActiveRankVO> getUserActiveRank(Integer days, Integer limit) {
        Date endDate = new Date();
        Date startDate = getDateBefore(days);
        return userActiveMapper.getUserActiveRank(startDate, endDate, limit);
    }

    /**
     * 执行每日数据统计（定时任务调用）
     *
     * 统计昨天的数据并写入统计表，包括：
     * - 系统级数据：新增用户数、新增帖子数、新增评论数等
     * - 分类级数据：各分类下的新增帖子数
     *
     * 使用@Transactional确保两个统计操作要么都成功，要么都回滚
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void statDailyData() {
        Date yesterday = getDateBefore(1); // 统计昨天的数据

        // 统计系统级数据（新增用户、帖子、评论等）
        systemStatMapper.statDailyData(yesterday);

        // 统计分类级数据（各分类新增帖子数）
        categoryStatMapper.statDailyData(yesterday);
    }

    /**
     * 更新用户活跃度（异步执行，不阻塞主流程）
     *
     * 在用户发帖、评论、点赞时被调用，累加当天的活跃度数据
     * 使用@Async注解异步执行，避免影响主业务响应速度
     *
     * @param userId       用户ID
     * @param postCount    本次新增发帖数（0或1）
     * @param commentCount 本次新增评论数（0或1）
     * @param likeCount    本次新增点赞数（0或1）
     */
    @Override
    @Async
    public void updateUserActive(Long userId, Integer postCount, Integer commentCount, Integer likeCount) {
        if (userId == null) {
            return;
        }
        Date today = new Date();
        // 更新或插入当天的用户活跃度记录（如果当天已有记录则累加）
        userActiveMapper.updateUserActive(userId, today, postCount, commentCount, likeCount);
    }

    /**
     * 工具方法：获取N天前的日期
     */
    private Date getDateBefore(Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        return calendar.getTime();
    }
}
