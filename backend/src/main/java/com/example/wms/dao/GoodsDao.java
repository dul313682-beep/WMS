package com.example.wms.dao;

import com.example.wms.dto.GoodsQuery;
import com.example.wms.entity.Goods;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class GoodsDao {

    private final JdbcTemplate jdbcTemplate;

    public GoodsDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(GoodsQuery query) {
        StringBuilder sql = new StringBuilder("select count(*) from goods g left join warehouse w on g.warehouse_id = w.id where 1=1");
        List<Object> params = buildQueryConditions(query, sql);
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count == null ? 0L : count;
    }

    public List<Goods> page(GoodsQuery query) {
        StringBuilder sql = new StringBuilder(
                "select g.id, g.name, g.category, g.price, g.stock, g.unit, g.warehouse_id, w.name as warehouse_name, g.created_time " +
                "from goods g left join warehouse w on g.warehouse_id = w.id where 1=1");
        List<Object> params = buildQueryConditions(query, sql);
        sql.append(" order by g.id desc limit ?, ?");
        params.add(query.getOffset());
        params.add(query.getSize());
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(Goods.class), params.toArray());
    }

    private List<Object> buildQueryConditions(GoodsQuery query, StringBuilder sql) {
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and (g.name like ? or g.category like ?)");
            params.add("%" + query.getKeyword() + "%");
            params.add("%" + query.getKeyword() + "%");
        }
        if (StringUtils.hasText(query.getCategory())) {
            sql.append(" and g.category like ?");
            params.add("%" + query.getCategory() + "%");
        }
        return params;
    }

    public List<Goods> listAll() {
        String sql = "select g.id, g.name, g.category, g.price, g.stock, g.unit, g.warehouse_id, w.name as warehouse_name, g.created_time " +
                "from goods g left join warehouse w on g.warehouse_id = w.id order by g.id desc";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Goods.class));
    }

    public List<Goods> listWarningGoods() {
        String sql = "select g.id, g.name, g.category, g.price, g.stock, g.unit, g.warehouse_id, w.name as warehouse_name, g.created_time " +
                "from goods g left join warehouse w on g.warehouse_id = w.id where g.stock < 10 order by g.stock asc";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Goods.class));
    }

    public Goods findById(Long id) {
        String sql = "select g.id, g.name, g.category, g.price, g.stock, g.unit, g.warehouse_id, w.name as warehouse_name, g.created_time " +
                "from goods g left join warehouse w on g.warehouse_id = w.id where g.id = ?";
        List<Goods> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Goods.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insert(Goods goods) {
        String sql = "insert into goods(name, category, price, stock, unit, warehouse_id) values (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, goods.getName(), goods.getCategory(), goods.getPrice(), goods.getStock(), goods.getUnit(), goods.getWarehouseId());
    }

    public int update(Goods goods) {
        String sql = "update goods set name = ?, category = ?, price = ?, stock = ?, unit = ?, warehouse_id = ? where id = ?";
        return jdbcTemplate.update(sql, goods.getName(), goods.getCategory(), goods.getPrice(), goods.getStock(), goods.getUnit(), goods.getWarehouseId(), goods.getId());
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("delete from goods where id = ?", id);
    }

    public int addStock(Long goodsId, Integer quantity) {
        return jdbcTemplate.update("update goods set stock = stock + ? where id = ?", quantity, goodsId);
    }

    public int reduceStock(Long goodsId, Integer quantity) {
        return jdbcTemplate.update("update goods set stock = stock - ? where id = ? and stock >= ?", quantity, goodsId, quantity);
    }

    public long totalCount() {
        Long count = jdbcTemplate.queryForObject("select count(*) from goods", Long.class);
        return count == null ? 0L : count;
    }

    public long warningCount() {
        Long count = jdbcTemplate.queryForObject("select count(*) from goods where stock < 10", Long.class);
        return count == null ? 0L : count;
    }

    public Integer totalStock() {
        Integer total = jdbcTemplate.queryForObject("select ifnull(sum(stock), 0) from goods", Integer.class);
        return total == null ? 0 : total;
    }
}
