package com.oddfar.campus.common.domain;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.oddfar.campus.common.enums.BizCodeEnum;

import java.util.HashMap;
import java.util.Map;

/**
 * 返回数据
 */
public class R<T> extends HashMap<String, Object> {
    private static final long serialVersionUID = 1L;

    public R setData(T data) {
        put("data", data);
        return this;
    }

    //利用fastjson进行逆转
    public <U> U getData(String key, TypeReference<U> typeReference) {
        Object data = get(key);//默认是map
        String s = JSON.toJSONString(data);
        U u = JSON.parseObject(s, typeReference);
        return u;
    }

    //利用fastjson进行逆转
    public <U> U getData(TypeReference<U> typeReference) {
        Object data = get("data");
        String s = JSON.toJSONString(data);
        U u = JSON.parseObject(s, typeReference);
        return u;
    }


    public R() {
        put("code", 200);
        put("msg", "success");
    }

    public static <T> R<T> error() {
        return error(500, "未知异常,请联系管理员");
    }

    public static <T> R<T> error(String msg) {
        return error(500, msg);
    }

    public static <T> R<T> error(int code, String msg) {
        R<T> r = new R<>();
        r.put("code", code);
        r.put("msg", msg);
        return r;
    }

    public static <T> R<T> error(BizCodeEnum bizCodeEnum) {
        R<T> r = new R<>();
        r.put("code", bizCodeEnum.getCode());
        r.put("msg", bizCodeEnum.getMsg());
        return r;
    }

    public static <T> R<T> ok(String msg) {
        R<T> r = new R<>();
        r.put("msg", msg);
        return r;
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.put("data", data);
        return r;
    }

    public static <T> R<T> ok(Map<String, Object> map) {
        R<T> r = new R<>();
        r.putAll(map);
        return r;
    }

    public static <T> R<T> ok() {
        return new R<>();
    }

    public R<T> put(String key, Object value) {
        super.put(key, value);
        return this;
    }

    public R<T> put(Object value) {
        super.put("data", value);
        return this;
    }

    public R<T> put(PageResult pageResult) {
        super.put("rows", pageResult.getRows());
        super.put("total", pageResult.getTotal());
        return this;
    }



    public Integer getCode() {
        return (Integer) this.get("code");
    }
}
