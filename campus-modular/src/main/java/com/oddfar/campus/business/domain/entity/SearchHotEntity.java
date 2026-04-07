package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 热门搜索实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_search_hot")
@EqualsAndHashCode(callSuper = true)
public class SearchHotEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 热搜主键
     */
    @TableId("hot_id")
    private Long hotId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索次数
     */
    private Integer searchCount;

    /**
     * 热度分数
     */
    private BigDecimal hotScore;
}
