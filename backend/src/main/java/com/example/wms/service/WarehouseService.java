package com.example.wms.service;

import com.example.wms.common.PageResult;
import com.example.wms.dao.WarehouseDao;
import com.example.wms.dto.PageQuery;
import com.example.wms.entity.Warehouse;
import com.example.wms.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseDao warehouseDao;

    public WarehouseService(WarehouseDao warehouseDao) {
        this.warehouseDao = warehouseDao;
    }

    public PageResult<Warehouse> page(PageQuery query) {
        return new PageResult<>(warehouseDao.count(query), warehouseDao.page(query));
    }

    public List<Warehouse> listAll() {
        return warehouseDao.listAll();
    }

    public Warehouse getById(Long id) {
        Warehouse warehouse = warehouseDao.findById(id);
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        return warehouse;
    }

    @Transactional
    public void save(Warehouse warehouse) {
        warehouseDao.insert(warehouse);
    }

    @Transactional
    public void update(Warehouse warehouse) {
        getById(warehouse.getId());
        warehouseDao.update(warehouse);
    }

    @Transactional
    public void delete(Long id) {
        if (warehouseDao.deleteById(id) == 0) {
            throw new BusinessException("删除失败，仓库不存在");
        }
    }
}
