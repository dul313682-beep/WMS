package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.dto.PageQuery;
import com.example.wms.entity.Warehouse;
import com.example.wms.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    public Result<?> page(@Valid PageQuery query) {
        return Result.success(warehouseService.page(query));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(warehouseService.listAll());
    }

    @PostMapping
    public Result<Void> save(@RequestBody Warehouse warehouse) {
        warehouseService.save(warehouse);
        return Result.success("新增成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        warehouse.setId(id);
        warehouseService.update(warehouse);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.delete(id);
        return Result.success("删除成功", null);
    }
}
