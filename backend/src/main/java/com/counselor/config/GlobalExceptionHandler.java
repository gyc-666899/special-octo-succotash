package com.counselor.config;

import com.counselor.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValidate(Exception ex) {
        String message = "参数错误";
        if (ex instanceof MethodArgumentNotValidException) {
            message = ((MethodArgumentNotValidException) ex).getBindingResult().getAllErrors().get(0).getDefaultMessage();
        } else if (ex instanceof BindException) {
            message = ((BindException) ex).getBindingResult().getAllErrors().get(0).getDefaultMessage();
        }
        return Result.fail(400, message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return Result.fail(400, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("data integrity violation traceId={}", traceId(), ex);
        return Result.fail(409, "数据已存在或存在关联约束，请检查后重试");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        String traceId = traceId();
        log.error("unhandled exception traceId={}", traceId, ex);
        return Result.fail(500, "系统繁忙，请稍后再试（追踪号：" + traceId + "）");
    }

    private String traceId() {
        String traceId = MDC.get(RequestTraceFilter.TRACE_ID);
        return traceId == null ? "unknown" : traceId;
    }
}
