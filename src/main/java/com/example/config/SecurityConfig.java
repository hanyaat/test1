package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@EnableWebSecurity
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // URLごとのアクセス許可
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/login",
                        "/user/signup",
                        "/webjars/**",
                        "/css/**",
                        "/js/**",
                        "/h2-console/**",
                        "/user/signup/rest"
                ).permitAll() // これらは認証不要
                
                .requestMatchers("/admin/**").hasRole("ADMIN") // ← 追加
                
                .anyRequest().authenticated() // それ以外は認証必須
            )
            // フォームログイン設定
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("userID")
                .passwordParameter("password")
                .failureUrl("/login?error")
                .defaultSuccessUrl("/user/list", true)
                .permitAll()
            )
            // ログアウト設定
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            // CSRFはH2コンソールだけ無効
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            // iframe対応（H2コンソール用）
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }

    /**
     * DB認証用 Provider（Spring Security 6）
     */
    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * パスワード暗号化（BCrypt）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*
     * インメモリ認証（必要ならコメント解除）
     *
     @Bean
     public UserDetailsService userDetailsService() {
         return new InMemoryUserDetailsManager(
             User.withUsername("user")
                 .password(passwordEncoder().encode("user"))
                 .roles("GENERAL")
                 .build(),
             User.withUsername("admin")
                 .password(passwordEncoder().encode("admin"))
                 .roles("ADMIN")
                 .build()
         );
     }
     */
}