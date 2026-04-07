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
 * 统计分析控制器（管理端）
 *
 * @author zhiyuan
 */
@RestController
@RequestMapping("/system/statistics")
public class StatisticsAdminController {

    @Resource
    private StatisticsService statisticsService;

    /**
     * 获取系统概览统计
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:overview')")
    @GetMapping("/overview")
    public R<SystemOverviewVO> getSystemOverview() {
        SystemOverviewVO overview = statisticsService.getSystemOverview();
        return R.ok(overview);
    }

    /**
     * 获取趋势统计
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:trend')")
    @GetMapping("/trend")
    public R<List<TrendStatVO>> getTrendStat(
            @RequestParam(defaultValue = "7") Integer days) {
        List<TrendStatVO> trendList = statisticsService.getTrendStat(days);
        return R.ok(trendList);
    }

    /**
     * 获取分类统计
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:category')")
    @GetMapping("/category")
    public R<List<CategoryStatVO>> getCategoryStat(
            @RequestParam(defaultValue = "7") Integer days) {
        List<CategoryStatVO> categoryList = statisticsService.getCategoryStat(days);
        return R.ok(categoryList);
    }

    /**
     * 获取用户活跃度排行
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
     * 手动触发统计（仅用于测试）
     */
    @PreAuthorize("@ss.hasPermi('system:statistics:stat')")
    @GetMapping("/stat")
    public R<Void> statDailyData() {
        statisticsService.statDailyData();
        return R.ok("统计完成");
    }
}
