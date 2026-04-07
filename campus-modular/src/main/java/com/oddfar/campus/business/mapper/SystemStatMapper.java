package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.SystemStatEntity;
import com.oddfar.campus.business.domain.vo.SystemOverviewVO;
import com.oddfar.campus.business.domain.vo.TrendStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 系统统计Mapper
 *
 * @author zhiyuan
 */
@Mapper
public interface SystemStatMapper extends BaseMapper<SystemStatEntity> {

    /**
     * 获取系统概览统计
     *
     * @return 系统概览统计
     */
    SystemOverviewVO getSystemOverview();

    /**
     * 获取趋势统计
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 趋势统计列表
     */
    List<TrendStatVO> getTrendStat(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    /**
     * 统计每日数据
     *
     * @param statDate 统计日期
     */
    void statDailyData(@Param("statDate") Date statDate);
}
