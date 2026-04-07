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
 * @author zhiyuan
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Resource
    private SystemStatMapper systemStatMapper;

    @Resource
    private CategoryStatMapper categoryStatMapper;

    @Resource
    private UserActiveMapper userActiveMapper;

    @Override
    public SystemOverviewVO getSystemOverview() {
        return systemStatMapper.getSystemOverview();
    }

    @Override
    public List<TrendStatVO> getTrendStat(Integer days) {
        Date endDate = new Date();
        Date startDate = getDateBefore(days);
        return systemStatMapper.getTrendStat(startDate, endDate);
    }

    @Override
    public List<CategoryStatVO> getCategoryStat(Integer days) {
        Date endDate = new Date();
        Date startDate = getDateBefore(days);
        return categoryStatMapper.getCategoryStat(startDate, endDate);
    }

    @Override
    public List<UserActiveRankVO> getUserActiveRank(Integer days, Integer limit) {
        Date endDate = new Date();
        Date startDate = getDateBefore(days);
        return userActiveMapper.getUserActiveRank(startDate, endDate, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void statDailyData() {
        Date yesterday = getDateBefore(1);

        // 统计系统数据
        systemStatMapper.statDailyData(yesterday);

        // 统计分类数据
        categoryStatMapper.statDailyData(yesterday);
    }

    @Override
    @Async
    public void updateUserActive(Long userId, Integer postCount, Integer commentCount, Integer likeCount) {
        if (userId == null) {
            return;
        }

        Date today = new Date();
        userActiveMapper.updateUserActive(userId, today, postCount, commentCount, likeCount);
    }

    /**
     * 获取N天前的日期
     */
    private Date getDateBefore(Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        return calendar.getTime();
    }
}
