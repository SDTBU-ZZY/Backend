package com.oddfar.campus.business.controller.admin;

import com.oddfar.campus.business.domain.vo.CategoryStatVO;
import com.oddfar.campus.business.domain.vo.SystemOverviewVO;
import com.oddfar.campus.business.domain.vo.TrendStatVO;
import com.oddfar.campus.business.domain.vo.UserActiveRankVO;
import com.oddfar.campus.business.service.StatisticsService;
import com.oddfar.campus.common.domain.R;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 统计分析控制器（管理后台专用）
 *
 * 提供管理后台"数据统计"页面所需的所有API接口。
 * 所有接口都需要管理员权限（通过@PreAuthorize注解控制）。
 *
 * 【对应前端页面】
 * vue_campus_admin/src/views/campus/statistics/index.vue
 * 页面包含：概览卡片、趋势折线图、分类饼图、用户活跃度排行表
 *
 */
@RestController
@RequestMapping("/system/statistics")
public class StatisticsAdminController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 获取系统概览统计
     * 返回四个核心指标：总帖子数、总用户数、总评论数、总点赞数
     * 对应前端页面顶部的四个数字卡片
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:overview')")
    @GetMapping("/overview")
    public R<SystemOverviewVO> getSystemOverview() {
        SystemOverviewVO overview = statisticsService.getSystemOverview();
        return R.ok(overview);
    }

    /**
     * 获取趋势统计数据
     * 返回每天的新增用户数、新增帖子数、新增评论数
     * 对应前端的ECharts折线图，支持切换7天/15天/30天
     *
     * @param days 查询天数，默认7天
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:trend')")
    @GetMapping("/trend")
    public R<List<TrendStatVO>> getTrendStat(
            @RequestParam(defaultValue = "7") Integer days) {
        List<TrendStatVO> trendList = statisticsService.getTrendStat(days);
        return R.ok(trendList);
    }

    /**
     * 获取分类统计数据
     * 返回各内容分类的帖子数量分布
     * 对应前端的ECharts饼图
     *
     * @param days 统计时间范围，默认7天
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:category')")
    @GetMapping("/category")
    public R<List<CategoryStatVO>> getCategoryStat(
            @RequestParam(defaultValue = "7") Integer days) {
        List<CategoryStatVO> categoryList = statisticsService.getCategoryStat(days);
        return R.ok(categoryList);
    }

    /**
     * 获取用户活跃度排行榜
     * 综合发帖、评论、点赞计算活跃度得分，返回排名前N的用户
     * 对应前端的排行榜表格
     *
     * @param days  统计时间范围，默认7天
     * @param limit 返回条数，默认10
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:user')")
    @GetMapping("/user/rank")
    public R<List<UserActiveRankVO>> getUserActiveRank(
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<UserActiveRankVO> rankList = statisticsService.getUserActiveRank(days, limit);
        return R.ok(rankList);
    }

    /**
     * 手动触发每日统计（测试/运维用）
     * 正常情况下由定时任务自动执行，此接口用于手动补跑
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:stat')")
    @GetMapping("/stat")
    public R<Void> statDailyData() {
        statisticsService.statDailyData();
        return R.ok("统计完成");
    }
}
