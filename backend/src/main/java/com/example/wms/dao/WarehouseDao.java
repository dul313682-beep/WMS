package com.example.wms.dao;

import com.example.wms.dto.PageQuery;
import com.example.wms.entity.Warehouse;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class WarehouseDao {

    private final JdbcTemplate jdbcTemplate;

    public WarehouseDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count(PageQuery query) {
        StringBuilder sql = new StringBuilder("select count(*) from warehouse where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and (name like ? or address like ?)");
            params.add("%" + query.getKeyword() + "%");
            params.add("%" + query.getKeyword() + "%");
        }
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count == null ? 0L : count;
    }

    public List<Warehouse> page(PageQuery query) {
        StringBuilder sql = new StringBuilder("select id, name, address, manager, phone, created_time from warehouse where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and (name like ? or address like ?)");
            params.add("%" + query.getKeyword() + "%");
            params.add("%" + query.getKeyword() + "%");
        }
        sql.append(" order by id desc limit ?, ?");
        params.add(query.getOffset());
        params.add(query.getSize());
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(Warehouse.class), params.toArray());
    }

    public List<Warehouse> listAll() {
        String sql = "select id, name, address, manager, phone, created_time from warehouse order by id desc";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Warehouse.class));
    }

    public Warehouse findById(Long id) {
        String sql = "select id, name, address, manager, phone, created_time from warehouse where id = ?";
        List<Warehouse> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Warehouse.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insert(Warehouse warehouse) {
        String sql = "insert into warehouse(name, address, manager, phone) values (?, ?, ?, ?)";
        return jdbcTemplate.update(sql, warehouse.getName(), warehouse.getAddress(), warehouse.getManager(), warehouse.getPhone());
    }

    public int update(Warehouse warehouse) {
        String sql = "update warehouse set name = ?, address = ?, manager = ?, phone = ? where id = ?";
        return jdbcTemplate.update(sql, warehouse.getName(), warehouse.getAddress(), warehouse.getManager(), warehouse.getPhone(), warehouse.getId());
    }

    public int deleteById(Long id) {
        String sql = "delete from warehouse where id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public long totalCount() {
        Long count = jdbcTemplate.queryForObject("select count(*) from warehouse", Long.class);
        return count == null ? 0L : count;
    }
}
