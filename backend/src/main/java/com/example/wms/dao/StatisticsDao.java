package com.example.wms.dao;

import com.example.wms.vo.PieVO;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StatisticsDao {

    private final JdbcTemplate jdbcTemplate;

    public StatisticsDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PieVO> stockCategoryPie() {
        String sql = "select category as name, ifnull(sum(stock), 0) as value from goods group by category order by value desc";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(PieVO.class));
    }
}
