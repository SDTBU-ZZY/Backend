package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.SearchHistoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搜索历史Mapper接口
 *
 * @author zhiyuan
 */
@Mapper
public interface SearchHistoryMapper extends BaseMapper<SearchHistoryEntity> {

    /**
     * 获取用户搜索历史
     *
     * @param userId 用户ID
     * @param limit  数量限制
     * @return 搜索历史列表
     */
    List<SearchHistoryEntity> selectUserHistory(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 更新搜索次数
     *
     * @param userId  用户ID
     * @param keyword 关键词
     */
    void updateSearchCount(@Param("userId") Long userId, @Param("keyword") String keyword);

    /**
     * 删除用户搜索历史
     *
     * @param userId 用户ID
     */
    void deleteUserHistory(@Param("userId") Long userId);
}
