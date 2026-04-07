package com.oddfar.campus.business.enums;

/**
 * 推荐类型枚举
 *
 * @author zhiyuan
 */
public enum RecommendTypeEnum {

    /**
     * 协同过滤推荐
     */
    COLLABORATIVE(1, "协同过滤"),

    /**
     * 基于内容的推荐
     */
    CONTENT_BASED(2, "内容推荐"),

    /**
     * 热门推荐
     */
    HOT(3, "热门推荐"),

    /**
     * 新内容推荐
     */
    NEW(4, "新内容推荐");

    private final Integer code;
    private final String desc;

    RecommendTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
