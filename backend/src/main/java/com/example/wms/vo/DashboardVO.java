package com.example.wms.vo;

import java.math.BigDecimal;

public class DashboardVO {

    private Long userCount;
    private Long goodsCount;
    private Long warehouseCount;
    private Long warningCount;
    private Integer totalStock;
    private BigDecimal inboundAmount;
    private BigDecimal outboundAmount;

    public Long getUserCount() {
        return userCount;
    }

    public void setUserCount(Long userCount) {
        this.userCount = userCount;
    }

    public Long getGoodsCount() {
        return goodsCount;
    }

    public void setGoodsCount(Long goodsCount) {
        this.goodsCount = goodsCount;
    }

    public Long getWarehouseCount() {
        return warehouseCount;
    }

    public void setWarehouseCount(Long warehouseCount) {
        this.warehouseCount = warehouseCount;
    }

    public Long getWarningCount() {
        return warningCount;
    }

    public void setWarningCount(Long warningCount) {
        this.warningCount = warningCount;
    }

    public Integer getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public BigDecimal getInboundAmount() {
        return inboundAmount;
    }

    public void setInboundAmount(BigDecimal inboundAmount) {
        this.inboundAmount = inboundAmount;
    }

    public BigDecimal getOutboundAmount() {
        return outboundAmount;
    }

    public void setOutboundAmount(BigDecimal outboundAmount) {
        this.outboundAmount = outboundAmount;
    }
}
