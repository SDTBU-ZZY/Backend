package com.oddfar.campus.business.enums;

/**
 * 消息类型枚举
 *
 * @author zhiyuan
 */
public enum MessageTypeEnum {

    /**
     * 点赞通知
     */
    LIKE(1, "点赞通知"),

    /**
     * 评论通知
     */
    COMMENT(2, "评论通知"),

    /**
     * 关注通知
     */
    FOLLOW(3, "关注通知"),

    /**
     * 系统通知
     */
    SYSTEM(4, "系统通知"),

    /**
     * @提醒通知
     */
    AT(5, "@提醒通知");

    private final Integer code;
    private final String desc;

    MessageTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     */
    public static MessageTypeEnum getByCode(Integer code) {
        for (MessageTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
