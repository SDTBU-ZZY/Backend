package com.oddfar.campus.business.core.constant;

/**
 * 通用常量信息
 */
public class CampusConstant {


    /**
     * 绑定邮箱有效期（分钟）
     */
    public static final Integer BIND_MAIL_EXPIRATION = 10;

    /**
     * 重发验证码有效期（分钟）
     */
    public static final Integer REGISTER_REPEAT_EXPIRATION = 1;

    /**
     * 注册邮箱的key
     */
    public static final String BIND_MAIL_KEY = "bind_mails:";

    /**
     * 检测重复发送邮箱验证码的key
     */
    public static final String MAIL_CHECK_KEY = "mail_check_codes:";

    /**
     * 重置密码key
     */
    public static final String RESET_PWD_KEY = "reset_pwd:";

    /**
     * 重置密码code有效期（分钟）
     */
    public static final Integer RESET_PWD_EXPIRATION = 10;

    /**
     * 通用推荐缓存key
     */
    public static final String RECOMMEND_GENERAL_KEY = "recommend:general";

    /**
     * 用户个性化推荐缓存key前缀
     */
    public static final String RECOMMEND_USER_KEY_PREFIX = "recommend:user:";

    /**
     * 通用推荐缓存过期时间（分钟）
     */
    public static final Integer RECOMMEND_GENERAL_EXPIRATION = 30;

    /**
     * 用户个性化推荐缓存过期时间（分钟）
     */
    public static final Integer RECOMMEND_USER_EXPIRATION = 15;

}
