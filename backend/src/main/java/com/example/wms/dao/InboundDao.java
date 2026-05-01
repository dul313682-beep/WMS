package com.example.wms.dao;

import com.example.wms.dto.PageQuery;
import com.example.wms.entity.InboundDetail;
import com.example.wms.entity.InboundOrder;
import com.example.wms.vo.TrendVO;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class InboundDao {

    private final JdbcTemplate jdbcTemplate;

    public InboundDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(PageQuery query) {
        StringBuilder sql = new StringBuilder("select count(*) from inbound_order io where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and io.order_no like ?");
            params.add("%" + query.getKeyword() + "%");
        }
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count == null ? 0L : count;
    }

    public List<InboundOrder> page(PageQuery query) {
        StringBuilder sql = new StringBuilder(
                "select io.id, io.order_no, io.warehouse_id, w.name as warehouse_name, io.operator_id, u.real_name as operator_name, " +
                        "io.total_amount, io.remark, io.created_time " +
                        "from inbound_order io " +
                        "left join warehouse w on io.warehouse_id = w.id " +
                        "left join `user` u on io.operator_id = u.id where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and io.order_no like ?");
            params.add("%" + query.getKeyword() + "%");
        }
        sql.append(" order by io.id desc limit ?, ?");
        params.add(query.getOffset());
        params.add(query.getSize());
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(InboundOrder.class), params.toArray());
    }

    public long insertOrder(InboundOrder order) {
        String sql = "insert into inbound_order(order_no, warehouse_id, operator_id, total_amount, remark) values (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, order.getOrderNo());
            ps.setLong(2, order.getWarehouseId());
            ps.setLong(3, order.getOperatorId());
            ps.setBigDecimal(4, order.getTotalAmount());
            ps.setString(5, order.getRemark());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() == null ? 0L : keyHolder.getKey().longValue();
    }

    public int insertDetail(InboundDetail detail) {
        String sql = "insert into inbound_detail(order_id, goods_id, quantity, price, subtotal) values (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, detail.getOrderId(), detail.getGoodsId(), detail.getQuantity(), detail.getPrice(), detail.getSubtotal());
    }

    public List<InboundDetail> listDetailsByOrderId(Long orderId) {
        String sql = "select d.id, d.order_id, d.goods_id, g.name as goods_name, d.quantity, d.price, d.subtotal " +
                "from inbound_detail d left join goods g on d.goods_id = g.id where d.order_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(InboundDetail.class), orderId);
    }

    public List<TrendVO> inboundTrend() {
        String sql = "select date_format(created_time, '%Y-%m') as month, ifnull(sum(total_amount), 0) as total_amount " +
                "from inbound_order group by date_format(created_time, '%Y-%m') order by month";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TrendVO.class));
    }

    public java.math.BigDecimal totalAmount() {
        java.math.BigDecimal total = jdbcTemplate.queryForObject("select ifnull(sum(total_amount), 0) from inbound_order", java.math.BigDecimal.class);
        return total == null ? java.math.BigDecimal.ZERO : total;
    }
}
