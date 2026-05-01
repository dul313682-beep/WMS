package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.dto.InboundCreateRequest;
import com.example.wms.dto.PageQuery;
import com.example.wms.service.InboundService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/inbounds")
public class InboundController {

    private final InboundService inboundService;

    public InboundController(InboundService inboundService) {
        this.inboundService = inboundService;
    }

    @GetMapping
    public Result<?> page(@Valid PageQuery query) {
        return Result.success(inboundService.page(query));
    }

    @GetMapping("/{orderId}/details")
    public Result<?> details(@PathVariable Long orderId) {
        return Result.success(inboundService.details(orderId));
    }

    @PostMapping
    public Result<?> create(@RequestBody @Valid InboundCreateRequest request) {
        return Result.success("入库成功", inboundService.create(request));
    }
}
