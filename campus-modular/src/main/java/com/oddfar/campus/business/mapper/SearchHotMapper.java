package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.SearchHotEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 热门搜索Mapper接口
 *
 * @author zhiyuan
 */
@Mapper
public interface SearchHotMapper extends BaseMapper<SearchHotEntity> {

    /**
     * 获取热门搜索列表
     *
     * @param limit 数量限制
     * @return 热门搜索列表
     */
    List<SearchHotEntity> selectHotList(@Param("limit") Integer limit);

    /**
     * 更新热门搜索
     *
     * @param keyword 关键词
     */
    void updateHotSearch(@Param("keyword") String keyword);

    /**
     * 更新热度分数
     */
    void updateHotScore();
}
