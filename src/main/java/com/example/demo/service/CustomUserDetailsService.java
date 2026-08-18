package com.example.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

/**
 * Spring Securityへログインユーザーの情報を提供するサービス。
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * UserRepositoryをコンストラクタインジェクションする。
     *
     * @param userRepository ユーザー情報を取得するRepository
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * ユーザーIDを使ってデータベースからユーザーを取得する。
     *
     * @param userId ログイン画面で入力されたユーザーID
     * @return Spring Securityが認証に使用するユーザー情報
     * @throws UsernameNotFoundException ユーザーが存在しない場合
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userId)
            throws UsernameNotFoundException {

        String normalizedUserId = normalizeUserId(userId);

        User user = userRepository
                .findByUserId(normalizedUserId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "ユーザーIDまたはパスワードが正しくありません。"
                ));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUserId())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.isEnabled())
                .build();
    }

    /**
     * ユーザーIDの前後にある空白を除去する。
     */
    private String normalizeUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new UsernameNotFoundException(
                    "ユーザーIDまたはパスワードが正しくありません。"
            );
        }

        return userId.trim();
    }
}