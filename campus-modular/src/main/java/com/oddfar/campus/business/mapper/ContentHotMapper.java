package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.ContentHotEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 内容热度Mapper接口
 *
 * @author zhiyuan
 */
@Mapper
public interface ContentHotMapper extends BaseMapper<ContentHotEntity> {

    /**
     * 获取热门内容ID列表
     *
     * @param limit 数量限制
     * @return 内容ID列表
     */
    List<Long> selectHotContentIds(@Param("limit") Integer limit);

    /**
     * 更新内容热度分数
     *
     * @param contentId 内容ID
     */
    void updateHotScore(@Param("contentId") Long contentId);
}
