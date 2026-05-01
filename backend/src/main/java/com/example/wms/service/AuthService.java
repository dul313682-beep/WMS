package com.example.wms.service;

import com.example.wms.dao.UserDao;
import com.example.wms.dto.LoginRequest;
import com.example.wms.dto.RegisterRequest;
import com.example.wms.entity.User;
import com.example.wms.exception.BusinessException;
import com.example.wms.util.PasswordUtil;
import com.example.wms.util.TokenStore;
import com.example.wms.vo.AuthResponseVO;
import com.example.wms.vo.LoginUserVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public AuthResponseVO login(LoginRequest request) {
        User user = userDao.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }
        if (!user.getPassword().equals(PasswordUtil.encrypt(request.getPassword()))) {
            throw new BusinessException("密码错误");
        }
        LoginUserVO loginUserVO = buildLoginUser(user);
        String token = TokenStore.create(loginUserVO);
        AuthResponseVO responseVO = new AuthResponseVO();
        responseVO.setToken(token);
        responseVO.setUserInfo(loginUserVO);
        return responseVO;
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userDao.findByUsername(request.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encrypt(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        userDao.insert(user);
    }

    private LoginUserVO buildLoginUser(User user) {
        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setId(user.getId());
        loginUserVO.setUsername(user.getUsername());
        loginUserVO.setRealName(user.getRealName());
        loginUserVO.setRole(user.getRole());
        return loginUserVO;
    }
}
