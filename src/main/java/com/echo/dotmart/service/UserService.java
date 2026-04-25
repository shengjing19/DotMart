package com.echo.dotmart.service;

import com.echo.dotmart.entity.User;
import com.echo.dotmart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 检查邮箱是否存在
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    // 注册逻辑
    @Transactional
    public User register(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("该邮箱已被注册");
        }

        // 截取邮箱前缀作为默认用户名
        int atIndex = email.indexOf("@");
        String prefix = email.substring(0, atIndex);
        if (prefix.length() > 8) {
            prefix = prefix.substring(0, 8);
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(password); // 后续进行 BCrypt 加密
        user.setFullName(prefix);

        return userRepository.save(user);
    }

    // 登录逻辑
    @Transactional
    public User login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 简单明文比对
            if (user.getPassword().equals(password)) {
                user.setLastLoginAt(LocalDateTime.now());
                userRepository.save(user); // 更新登录时间
                return user;
            }
        }
        return null;
    }
}