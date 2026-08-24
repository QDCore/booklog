package com.booklog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.booklog.jwt.JwtAuthenticationEntryPoint;
import com.booklog.jwt.JwtAuthenticationFilter;

/**
 * Spring Security 설정. "무엇이 공개고 무엇이 보호인지" 규칙을 정하고,
 * 우리가 만든 JWT 필터를 보안 체인에 끼워 넣는다.
 */
@Configuration
@EnableWebSecurity   // Spring Security 활성화
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF 비활성화: 쿠키/세션 기반 공격 방어책인데, JWT를 헤더로 보내는 방식이라 불필요
                .csrf(csrf -> csrf.disable())
                // 세션을 사용하지 않음(STATELESS): 서버가 로그인 상태를 저장하지 않고 매 요청 토큰으로만 판단
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 접근 권한 규칙 (위에서부터 순서대로 적용)
                .authorizeHttpRequests(auth -> auth
                        // 회원가입/로그인은 누구나 접근 가능
                        .requestMatchers("/api/members/signup", "/api/members/login").permitAll()
                        // 게시글 조회(GET)는 누구나 접근 가능
                        .requestMatchers(HttpMethod.GET, "/api/posts/**").permitAll()
                        // 그 외 모든 요청(작성/수정/삭제 등)은 로그인 필수
                        .anyRequest().authenticated())
                // 인증 안 된 접근 시 우리 형식의 401 JSON으로 응답
                .exceptionHandling(handler ->
                        handler.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                // 우리 JWT 필터를 스프링 기본 인증 필터 앞에 삽입 → 요청 시 토큰을 먼저 검사
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
