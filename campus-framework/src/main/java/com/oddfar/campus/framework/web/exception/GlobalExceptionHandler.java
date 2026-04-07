package com.oddfar.campus.framework.web.exception;

import com.oddfar.campus.common.constant.HttpStatus;
import com.oddfar.campus.common.domain.R;
import com.oddfar.campus.common.exception.ServiceException;
import com.oddfar.campus.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.sql.SQLException;

/**
 * 全局异常处理器
 *
 * @author ruoyi
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public R handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());
        return R.error(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                          HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
        return R.error(e.getMessage());
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public R handleServiceException(ServiceException e, HttpServletRequest request) {
        log.error(e.getMessage(), e);
        Integer code = e.getCode();
        return StringUtils.isNotNull(code) ? R.error(code, e.getMessage()) : R.error(e.getMessage());
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public R handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生未知异常.", requestURI, e);
        return R.error(e.getMessage());
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public R handleException(Exception e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return R.error(e.getMessage());
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public R handleBindException(BindException e) {
        log.error(e.getMessage(), e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return R.error(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return R.error(message);
    }

    /**
     * 数据库异常处理
     */
    @ExceptionHandler(SQLException.class)
    public R handleSQLException(SQLException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生数据库异常.", requestURI, e);

        String message = "数据库操作失败";
        String errorMsg = e.getMessage();

        // 解析常见的数据库错误
        if (errorMsg != null) {
            if (errorMsg.contains("Unknown error 1054") || errorMsg.contains("Unknown column")) {
                message = "数据库字段不存在，请联系管理员检查数据库表结构";
            } else if (errorMsg.contains("Duplicate entry")) {
                message = "数据已存在，不能重复添加";
            } else if (errorMsg.contains("foreign key constraint")) {
                message = "数据存在关联，无法删除";
            } else if (errorMsg.contains("Data too long")) {
                message = "数据长度超出限制";
            } else if (errorMsg.contains("doesn't exist")) {
                message = "数据表不存在，请联系管理员";
            } else if (errorMsg.contains("Access denied")) {
                message = "数据库访问权限不足";
            } else if (errorMsg.contains("Connection refused")) {
                message = "数据库连接失败，请检查数据库服务";
            }
        }

        return R.error(HttpStatus.ERROR, message);
    }

    /**
     * 数据访问异常处理
     */
    @ExceptionHandler(DataAccessException.class)
    public R handleDataAccessException(DataAccessException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生数据访问异常.", requestURI, e);

        String message = "数据操作失败";
        String errorMsg = e.getMessage();

        if (errorMsg != null) {
            if (errorMsg.contains("Unknown error 1054") || errorMsg.contains("Unknown column")) {
                message = "数据库字段不存在，请联系管理员检查数据库表结构";
            } else if (errorMsg.contains("Duplicate entry")) {
                message = "数据已存在，不能重复添加";
            } else if (errorMsg.contains("foreign key constraint")) {
                message = "数据存在关联，无法删除";
            }
        }

        return R.error(HttpStatus.ERROR, message);
    }


}
