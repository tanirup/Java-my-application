package com.example.demo.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegisterForm;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 一般ユーザーを新規登録する
     */
    @Transactional
    public User register(RegisterForm form) {

        String userId = form.getUserId().trim();
        String name = form.getName().trim();

        // 同じユーザーIDが登録済みの場合
        if (userRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException(
                    "このユーザーIDはすでに使用されています。"
            );
        }

        // パスワードをBCryptでハッシュ化
        String encodedPassword =
                passwordEncoder.encode(form.getPassword());

        User user = new User(
                userId,
                encodedPassword,
                name,
                Role.USER
        );

        return userRepository.save(user);
    }

    /**
     * ユーザーIDからユーザーを検索する
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            return Optional.empty();
        }

        return userRepository.findByUserId(userId.trim());
    }

    /**
     * ユーザーIDが登録済みか確認する
     */
    @Transactional(readOnly = true)
    public boolean existsByUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            return false;
        }

        return userRepository.existsByUserId(userId.trim());
    }
}