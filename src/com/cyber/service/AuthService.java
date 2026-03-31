package com.cyber.service;

import com.cyber.dao.UserDao;
import com.cyber.model.User;
import com.cyber.model.enums.Role;
import com.cyber.util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User registerCustomer(String fullName, String phone, String username, String password) throws SQLException {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6 ký tự.");
        }
        Optional<User> existingUser = userDao.findByUsername(username);
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setUsername(username);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setBalance(BigDecimal.ZERO);
        user.setRole(Role.CUSTOMER);
        return userDao.create(user);
    }

    public User login(String username, String password) throws SQLException {
        User user = userDao.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu."));
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu.");
        }
        return user;
    }
}
