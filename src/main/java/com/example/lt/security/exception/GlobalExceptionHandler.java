package com.example.lt.security.exception;

import com.example.lt.common.Result;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
      return   Result.error(e.getCode(), e.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 提取第一个校验失败的错误信息
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        return Result.error(400, errorMsg);
    }
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        // 生产环境建议隐藏详细堆栈，仅返回通用提示
        return Result.error(500, "服务器内部错误：" + e.getMessage());
    }

}
