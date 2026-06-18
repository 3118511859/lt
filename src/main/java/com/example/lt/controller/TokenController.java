package com.example.lt.controller;

import com.example.lt.aspect.IdempotentAop;
import com.example.lt.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TokenController {

    private final IdempotentAop idempotentAop;

    public TokenController(IdempotentAop idempotentAop) {
        this.idempotentAop = idempotentAop;
    }

    @GetMapping("/getToken")
    public Result getToken() {
        // 默认60秒有效期
        String token = idempotentAop.createToken(60);
        return Result.success(token);
    }
}
