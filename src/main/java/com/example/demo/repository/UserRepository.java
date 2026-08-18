package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // ユーザーIDから1人のユーザーを検索する
    Optional<User> findByUserId(String userId);

    // 同じユーザーIDがすでに登録されているか確認する
    boolean existsByUserId(String userId);
}