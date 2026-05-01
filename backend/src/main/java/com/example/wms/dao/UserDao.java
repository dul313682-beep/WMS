package com.example.wms.dao;

import com.example.wms.dto.PageQuery;
import com.example.wms.entity.User;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public User findByUsername(String username) {
        String sql = "select id, username, password, real_name, role, phone, created_time from `user` where username = ?";
        List<User> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class), username);
        return list.isEmpty() ? null : list.get(0);
    }

    public User findById(Long id) {
        String sql = "select id, username, real_name, role, phone, created_time from `user` where id = ?";
        List<User> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public long count(PageQuery query) {
        StringBuilder sql = new StringBuilder("select count(*) from `user` where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and (username like ? or real_name like ?)");
            params.add("%" + query.getKeyword() + "%");
            params.add("%" + query.getKeyword() + "%");
        }
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count == null ? 0L : count;
    }

    public List<User> page(PageQuery query) {
        StringBuilder sql = new StringBuilder("select id, username, real_name, role, phone, created_time from `user` where 1=1");
        List<Object> params = new ArrayList<>();
        if (StringUtils.hasText(query.getKeyword())) {
            sql.append(" and (username like ? or real_name like ?)");
            params.add("%" + query.getKeyword() + "%");
            params.add("%" + query.getKeyword() + "%");
        }
        sql.append(" order by id desc limit ?, ?");
        params.add(query.getOffset());
        params.add(query.getSize());
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(User.class), params.toArray());
    }

    public int insert(User user) {
        String sql = "insert into `user`(username, password, real_name, role, phone) values (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, user.getUsername(), user.getPassword(), user.getRealName(), user.getRole(), user.getPhone());
    }

    public int update(User user) {
        String sql = "update `user` set real_name = ?, role = ?, phone = ? where id = ?";
        return jdbcTemplate.update(sql, user.getRealName(), user.getRole(), user.getPhone(), user.getId());
    }

    public int updatePassword(Long id, String password) {
        String sql = "update `user` set password = ? where id = ?";
        return jdbcTemplate.update(sql, password, id);
    }

    public int deleteById(Long id) {
        String sql = "delete from `user` where id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public long totalCount() {
        Long count = jdbcTemplate.queryForObject("select count(*) from `user`", Long.class);
        return count == null ? 0L : count;
    }
}
