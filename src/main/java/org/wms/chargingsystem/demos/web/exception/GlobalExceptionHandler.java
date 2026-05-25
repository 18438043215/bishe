package org.wms.chargingsystem.demos.web.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.wms.chargingsystem.demos.web.pojo.Result;

// 🌟 @RestControllerAdvice：告诉 Spring，这是咱们系统的最高级公关部！
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 🌟 @ExceptionHandler：只要系统里抛出了 Exception（异常），就通通抓到这里来处理
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {

        // 1. 在后台控制台打印红色的报错日志（这是给咱们程序员自己看的，方便修Bug）
        e.printStackTrace();

        // 2. 核心魔法：把原本极其难看的 500 报错，包装成咱们统一的“标准快递箱”发给前端！
        // e.getMessage() 就是咱们之前在代码里写的 "余额不足..." 或者 "越权警告..."
        String errorMsg = e.getMessage() != null ? e.getMessage() : "服务器开小差了，请稍后再试~";

        // 返回 Result.error，这样前端拿到的 code 就是 1，并且带有明确的中文提示
        return Result.error(errorMsg);
    }
}
