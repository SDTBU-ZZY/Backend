package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.CategoryStatEntity;
import com.oddfar.campus.business.domain.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 分类统计Mapper
 *
 * @author zhiyuan
 */
@Mapper
public interface CategoryStatMapper extends BaseMapper<CategoryStatEntity> {

    /**
     * 获取分类统计
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 分类统计列表
     */
    List<CategoryStatVO> getCategoryStat(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    /**
     * 统计分类每日数据
     *
     * @param statDate 统计日期
     */
    void statDailyData(@Param("statDate") Date statDate);
}
