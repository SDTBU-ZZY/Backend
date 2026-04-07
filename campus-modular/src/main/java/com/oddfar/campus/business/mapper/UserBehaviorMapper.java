package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.UserBehaviorEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户行为Mapper接口
 *
 * @author zhiyuan
 */
@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehaviorEntity> {

    /**
     * 获取用户最近浏览的内容分类
     *
     * @param userId 用户ID
     * @param limit  数量限制
     * @return 分类ID列表
     */
    List<Long> selectRecentViewCategories(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 获取用户行为统计
     *
     * @param userId 用户ID
     * @return 行为统计
     */
    Map<String, Object> selectUserBehaviorStats(@Param("userId") Long userId);

    /**
     * 获取相似用户（基于行为相似度）
     *
     * @param userId 用户ID
     * @param limit  数量限制
     * @return 相似用户ID列表
     */
    List<Long> selectSimilarUsers(@Param("userId") Long userId, @Param("limit") Integer limit);
}
