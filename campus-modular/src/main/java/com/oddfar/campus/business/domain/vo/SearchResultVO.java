package com.oddfar.campus.business.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 搜索结果VO
 *
 * @author zhiyuan
 */
@Data
public class SearchResultVO {

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索结果列表
     */
    private List<ContentVo> contentList;

    /**
     * 总数量
     */
    private Long total;

    /**
     * 搜索建议
     */
    private List<String> suggestions;

    /**
     * 相关搜索
     */
    private List<String> relatedSearches;
}
