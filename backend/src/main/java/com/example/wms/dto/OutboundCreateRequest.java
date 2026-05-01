package com.example.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class OutboundCreateRequest {

    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    @NotNull(message = "操作人不能为空")
    private Long operatorId;

    private String remark;

    @Valid
    @NotEmpty(message = "出库明细不能为空")
    private List<OrderItemRequest> details;

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<OrderItemRequest> getDetails() {
        return details;
    }

    public void setDetails(List<OrderItemRequest> details) {
        this.details = details;
    }
}
