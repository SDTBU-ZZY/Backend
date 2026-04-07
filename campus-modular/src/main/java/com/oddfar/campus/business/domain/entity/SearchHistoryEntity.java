package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 搜索历史实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_search_history")
@EqualsAndHashCode(callSuper = true)
public class SearchHistoryEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 历史主键
     */
    @TableId("history_id")
    private Long historyId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索次数
     */
    private Integer searchCount;

    /**
     * 逻辑删除
     */
    private Integer delFlag;
}
