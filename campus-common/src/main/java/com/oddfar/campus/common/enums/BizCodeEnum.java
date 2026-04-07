package com.oddfar.campus.common.enums;

/***
 * 错误码和错误信息定义类
 * 1. 错误码定义规则为5为数字
 * 2. 前两位表示业务场景，最后三位表示错误码。例如：100001。10:通用 001:系统未知异常
 * 3. 维护错误码后需要维护错误描述，将他们定义为枚举形式
 * 错误码列表：
 *  10: 通用
 *      001：参数格式校验
 *
 *
 */
public enum BizCodeEnum {
    UNKNOWN_EXCEPTION(10000, "系统未知错误"),
    VALID_EXCEPTION(10001, "参数校验异常"),
    DATABASE_EXCEPTION(10002, "数据库操作失败"),
    SQL_SYNTAX_EXCEPTION(10003, "数据库字段不存在"),
    DUPLICATE_KEY_EXCEPTION(10004, "数据已存在"),
    FOREIGN_KEY_EXCEPTION(10005, "数据存在关联，无法删除"),
    DATA_TOO_LONG_EXCEPTION(10006, "数据长度超出限制"),
    TABLE_NOT_EXIST_EXCEPTION(10007, "数据表不存在"),
    ACCESS_DENIED_EXCEPTION(10008, "数据库访问权限不足"),
    CONNECTION_EXCEPTION(10009, "数据库连接失败");

    private Integer code;
    private String msg;

    private BizCodeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
