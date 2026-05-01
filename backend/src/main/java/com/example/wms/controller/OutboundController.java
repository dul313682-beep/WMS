package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.dto.OutboundCreateRequest;
import com.example.wms.dto.PageQuery;
import com.example.wms.service.OutboundService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/outbounds")
public class OutboundController {

    private final OutboundService outboundService;

    public OutboundController(OutboundService outboundService) {
        this.outboundService = outboundService;
    }

    @GetMapping
    public Result<?> page(@Valid PageQuery query) {
        return Result.success(outboundService.page(query));
    }

    @GetMapping("/{orderId}/details")
    public Result<?> details(@PathVariable Long orderId) {
        return Result.success(outboundService.details(orderId));
    }

    @PostMapping
    public Result<?> create(@RequestBody @Valid OutboundCreateRequest request) {
        return Result.success("出库成功", outboundService.create(request));
    }
}
