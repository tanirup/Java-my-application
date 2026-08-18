package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.demo.service.CustomUserDetailsService;

/**
 * WebShopの認証・認可設定。
 */
@Configuration
public class SecurityConfig {

    /**
     * パスワードのハッシュ化と照合に使用する。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * MySQLに保存されたユーザー情報を使って認証する。
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * URLごとのアクセス権限とログイン・ログアウトを設定する。
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider,
            CustomUserDetailsService userDetailsService
    ) throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(authorize -> authorize

                // ログイン前でもアクセス可能
                .requestMatchers(
                    "/",
                    "/login",
                    "/webshop",
                    "/webshop/register",
                    "/UserLogin",
                    "/error",
                    "/favicon.ico"
                ).permitAll()

                // CSS、JavaScript、画像
                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // 管理者専用
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // その他のページはログイン必須
                .anyRequest()
                .authenticated()
            )

            .formLogin(form -> form
                .loginPage("/webshop")
                .loginProcessingUrl("/UserLogin")
                .usernameParameter("userId")
                .passwordParameter("password")
                .defaultSuccessUrl("/webshop/products", true)
                .failureUrl("/webshop?error")
                .permitAll()
            )

            .rememberMe(remember -> remember
                .rememberMeParameter("remember-me")
                .userDetailsService(userDetailsService)
                .tokenValiditySeconds(7 * 24 * 60 * 60)
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/webshop?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies(
                    "JSESSIONID",
                    "remember-me"
                )
                .permitAll()
            )

            .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }
}