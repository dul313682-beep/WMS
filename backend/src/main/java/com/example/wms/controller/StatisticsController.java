package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        return Result.success(statisticsService.dashboard());
    }

    @GetMapping
    public Result<?> statistics() {
        return Result.success(statisticsService.statisticsData());
    }
}
