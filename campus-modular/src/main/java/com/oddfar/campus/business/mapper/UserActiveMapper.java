package com.oddfar.campus.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oddfar.campus.business.domain.entity.UserActiveEntity;
import com.oddfar.campus.business.domain.vo.UserActiveRankVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 用户活跃度统计Mapper
 *
 * @author zhiyuan
 */
@Mapper
public interface UserActiveMapper extends BaseMapper<UserActiveEntity> {

    /**
     * 获取用户活跃度排行
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     数量限制
     * @return 用户活跃度排行列表
     */
    List<UserActiveRankVO> getUserActiveRank(@Param("startDate") Date startDate,
                                              @Param("endDate") Date endDate,
                                              @Param("limit") Integer limit);

    /**
     * 更新用户活跃度
     *
     * @param userId 用户ID
     * @param statDate 统计日期
     * @param postCount 发帖数增量
     * @param commentCount 评论数增量
     * @param likeCount 点赞数增量
     */
    void updateUserActive(@Param("userId") Long userId,
                          @Param("statDate") Date statDate,
                          @Param("postCount") Integer postCount,
                          @Param("commentCount") Integer commentCount,
                          @Param("likeCount") Integer likeCount);
}
