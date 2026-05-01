package com.example.wms.service;

import com.example.wms.common.PageResult;
import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.OutboundDao;
import com.example.wms.dao.UserDao;
import com.example.wms.dao.WarehouseDao;
import com.example.wms.dto.OrderItemRequest;
import com.example.wms.dto.OutboundCreateRequest;
import com.example.wms.dto.PageQuery;
import com.example.wms.entity.Goods;
import com.example.wms.entity.OutboundDetail;
import com.example.wms.entity.OutboundOrder;
import com.example.wms.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OutboundService {

    private final OutboundDao outboundDao;
    private final GoodsDao goodsDao;
    private final WarehouseDao warehouseDao;
    private final UserDao userDao;

    public OutboundService(OutboundDao outboundDao, GoodsDao goodsDao, WarehouseDao warehouseDao, UserDao userDao) {
        this.outboundDao = outboundDao;
        this.goodsDao = goodsDao;
        this.warehouseDao = warehouseDao;
        this.userDao = userDao;
    }

    public PageResult<OutboundOrder> page(PageQuery query) {
        return new PageResult<>(outboundDao.count(query), outboundDao.page(query));
    }

    public List<OutboundDetail> details(Long orderId) {
        return outboundDao.listDetailsByOrderId(orderId);
    }

    @Transactional
    public Map<String, Object> create(OutboundCreateRequest request) {
        validateBaseInfo(request.getWarehouseId(), request.getOperatorId());
        OutboundOrder order = new OutboundOrder();
        order.setOrderNo(generateOrderNo("CK"));
        order.setWarehouseId(request.getWarehouseId());
        order.setOperatorId(request.getOperatorId());
        order.setRemark(request.getRemark());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getDetails()) {
            Goods goods = goodsDao.findById(item.getGoodsId());
            if (goods == null) {
                throw new BusinessException("存在无效商品，出库失败");
            }
            if (goods.getStock() < item.getQuantity()) {
                throw new BusinessException("商品【" + goods.getName() + "】库存不足，当前库存：" + goods.getStock());
            }
            totalAmount = totalAmount.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        order.setTotalAmount(totalAmount);
        long orderId = outboundDao.insertOrder(order);

        for (OrderItemRequest item : request.getDetails()) {
            Goods goods = goodsDao.findById(item.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在，出库失败");
            }
            int affected = goodsDao.reduceStock(item.getGoodsId(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException("商品【" + goods.getName() + "】库存变化，请重新提交出库单");
            }
            OutboundDetail detail = new OutboundDetail();
            detail.setOrderId(orderId);
            detail.setGoodsId(item.getGoodsId());
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());
            detail.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            outboundDao.insertDetail(detail);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderNo", order.getOrderNo());
        result.put("totalAmount", totalAmount);
        return result;
    }

    private void validateBaseInfo(Long warehouseId, Long operatorId) {
        if (warehouseDao.findById(warehouseId) == null) {
            throw new BusinessException("仓库不存在");
        }
        if (userDao.findById(operatorId) == null) {
            throw new BusinessException("操作人不存在");
        }
    }

    private String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + (System.currentTimeMillis() % 1000);
    }
}
