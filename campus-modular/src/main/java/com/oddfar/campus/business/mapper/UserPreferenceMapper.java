package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.UserPreferenceEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户偏好Mapper接口
 *
 * @author zhiyuan
 */
@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreferenceEntity> {

    /**
     * 获取用户偏好的分类ID列表
     *
     * @param userId 用户ID
     * @param limit  数量限制
     * @return 分类ID列表
     */
    List<Long> selectPreferredCategories(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 更新用户偏好分数
     *
     * @param userId     用户ID
     * @param categoryId 分类ID
     * @param score      分数增量
     */
    void updatePreferenceScore(@Param("userId") Long userId,
                               @Param("categoryId") Long categoryId,
                               @Param("score") Double score);
}
