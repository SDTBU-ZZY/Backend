package com.oddfar.campus.business.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oddfar.campus.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 推荐记录实体类
 *
 * @author zhiyuan
 */
@Data
@TableName("campus_recommend_record")
@EqualsAndHashCode(callSuper = true)
public class RecommendRecordEntity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 记录主键
     */
    @TableId("record_id")
    private Long recordId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 推荐的内容ID
     */
    private Long contentId;

    /**
     * 推荐类型：1协同过滤,2内容推荐,3热门推荐,4新内容推荐
     */
    private Integer recommendType;

    /**
     * 推荐分数
     */
    private BigDecimal recommendScore;

    /**
     * 是否点击：0未点击,1已点击
     */
    private Integer isClicked;

    /**
     * 点击时间
     */
    private Date clickTime;
}
