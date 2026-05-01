package com.example.wms.service;

import com.example.wms.common.PageResult;
import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.InboundDao;
import com.example.wms.dao.UserDao;
import com.example.wms.dao.WarehouseDao;
import com.example.wms.dto.InboundCreateRequest;
import com.example.wms.dto.OrderItemRequest;
import com.example.wms.dto.PageQuery;
import com.example.wms.entity.Goods;
import com.example.wms.entity.InboundDetail;
import com.example.wms.entity.InboundOrder;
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
public class InboundService {

    private final InboundDao inboundDao;
    private final GoodsDao goodsDao;
    private final WarehouseDao warehouseDao;
    private final UserDao userDao;

    public InboundService(InboundDao inboundDao, GoodsDao goodsDao, WarehouseDao warehouseDao, UserDao userDao) {
        this.inboundDao = inboundDao;
        this.goodsDao = goodsDao;
        this.warehouseDao = warehouseDao;
        this.userDao = userDao;
    }

    public PageResult<InboundOrder> page(PageQuery query) {
        return new PageResult<>(inboundDao.count(query), inboundDao.page(query));
    }

    public List<InboundDetail> details(Long orderId) {
        return inboundDao.listDetailsByOrderId(orderId);
    }

    @Transactional
    public Map<String, Object> create(InboundCreateRequest request) {
        validateBaseInfo(request.getWarehouseId(), request.getOperatorId());
        InboundOrder order = new InboundOrder();
        order.setOrderNo(generateOrderNo("RK"));
        order.setWarehouseId(request.getWarehouseId());
        order.setOperatorId(request.getOperatorId());
        order.setRemark(request.getRemark());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getDetails()) {
            Goods goods = goodsDao.findById(item.getGoodsId());
            if (goods == null) {
                throw new BusinessException("存在无效商品，入库失败");
            }
            totalAmount = totalAmount.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        order.setTotalAmount(totalAmount);
        long orderId = inboundDao.insertOrder(order);

        for (OrderItemRequest item : request.getDetails()) {
            InboundDetail detail = new InboundDetail();
            detail.setOrderId(orderId);
            detail.setGoodsId(item.getGoodsId());
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());
            detail.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            inboundDao.insertDetail(detail);
            goodsDao.addStock(item.getGoodsId(), item.getQuantity());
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
