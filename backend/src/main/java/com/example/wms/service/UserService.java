package com.example.wms.service;

import com.example.wms.common.PageResult;
import com.example.wms.dao.UserDao;
import com.example.wms.dto.PageQuery;
import com.example.wms.entity.User;
import com.example.wms.exception.BusinessException;
import com.example.wms.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public PageResult<User> page(PageQuery query) {
        return new PageResult<>(userDao.count(query), userDao.page(query));
    }

    public User getById(Long id) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Transactional
    public void save(User user) {
        if (userDao.findByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        userDao.insert(user);
    }

    @Transactional
    public void update(User user) {
        User dbUser = userDao.findById(user.getId());
        if (dbUser == null) {
            throw new BusinessException("用户不存在");
        }
        userDao.update(user);
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            userDao.updatePassword(user.getId(), PasswordUtil.encrypt(user.getPassword()));
        }
    }

    @Transactional
    public void delete(Long id) {
        if (userDao.deleteById(id) == 0) {
            throw new BusinessException("删除失败，用户不存在");
        }
    }
}
