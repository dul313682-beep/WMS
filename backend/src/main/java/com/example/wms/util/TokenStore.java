package com.example.wms.util;

import com.example.wms.vo.LoginUserVO;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TokenStore {

    private static final Map<String, LoginUserVO> TOKEN_CACHE = new ConcurrentHashMap<>();

    private TokenStore() {
    }

    public static String create(LoginUserVO loginUserVO) {
        String token = UUID.randomUUID().toString().replace("-", "");
        TOKEN_CACHE.put(token, loginUserVO);
        return token;
    }

    public static LoginUserVO get(String token) {
        return TOKEN_CACHE.get(token);
    }

    public static void remove(String token) {
        TOKEN_CACHE.remove(token);
    }
}
