package com.oddfar.campus.business.enums;

/**
 * 用户行为类型枚举
 *
 * @author zhiyuan
 */
public enum BehaviorTypeEnum {

    /**
     * 浏览
     */
    VIEW(1, "浏览"),

    /**
     * 点赞
     */
    LIKE(2, "点赞"),

    /**
     * 评论
     */
    COMMENT(3, "评论"),

    /**
     * 收藏
     */
    COLLECT(4, "收藏"),

    /**
     * 分享
     */
    SHARE(5, "分享");

    private final Integer code;
    private final String desc;

    BehaviorTypeEnum(Integer code, String desc) {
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
