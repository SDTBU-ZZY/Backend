package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * 推荐内容VO，承载推荐计算中间数据
 */
@Data
public class ContentRecommendVo {
    private Long contentId;
    private String content;
    private Long loveCount;
    private Long categoryId;
    private String categoryName;
    private Date createTime;
    private Integer commentCount;
    private Double score;
}
