package com.example.groupbuy.controller;

import com.example.groupbuy.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Result health() {
        return Result.success().data("status", "UP");
    }
}
