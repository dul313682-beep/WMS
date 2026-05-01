package com.example.wms.service;

import com.example.wms.common.PageResult;
import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.WarehouseDao;
import com.example.wms.dto.GoodsQuery;
import com.example.wms.entity.Goods;
import com.example.wms.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GoodsService {

    private final GoodsDao goodsDao;
    private final WarehouseDao warehouseDao;

    public GoodsService(GoodsDao goodsDao, WarehouseDao warehouseDao) {
        this.goodsDao = goodsDao;
        this.warehouseDao = warehouseDao;
    }

    public PageResult<Goods> page(GoodsQuery query) {
        return new PageResult<>(goodsDao.count(query), goodsDao.page(query));
    }

    public List<Goods> listAll() {
        return goodsDao.listAll();
    }

    public List<Goods> warningList() {
        return goodsDao.listWarningGoods();
    }

    public Goods getById(Long id) {
        Goods goods = goodsDao.findById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        return goods;
    }

    @Transactional
    public void save(Goods goods) {
        if (warehouseDao.findById(goods.getWarehouseId()) == null) {
            throw new BusinessException("所属仓库不存在");
        }
        goodsDao.insert(goods);
    }

    @Transactional
    public void update(Goods goods) {
        getById(goods.getId());
        if (warehouseDao.findById(goods.getWarehouseId()) == null) {
            throw new BusinessException("所属仓库不存在");
        }
        goodsDao.update(goods);
    }

    @Transactional
    public void delete(Long id) {
        if (goodsDao.deleteById(id) == 0) {
            throw new BusinessException("删除失败，商品不存在");
        }
    }
}
