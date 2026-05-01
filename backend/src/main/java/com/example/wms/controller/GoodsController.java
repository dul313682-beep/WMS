package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.dto.GoodsQuery;
import com.example.wms.entity.Goods;
import com.example.wms.service.GoodsService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @GetMapping
    public Result<?> page(@Valid GoodsQuery query) {
        return Result.success(goodsService.page(query));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(goodsService.listAll());
    }

    @GetMapping("/warning")
    public Result<?> warning() {
        return Result.success(goodsService.warningList());
    }

    @PostMapping
    public Result<Void> save(@RequestBody Goods goods) {
        goodsService.save(goods);
        return Result.success("新增成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Goods goods) {
        goods.setId(id);
        goodsService.update(goods);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success("删除成功", null);
    }
}
