package com.booklog.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * JWT(JSON Web Token)를 발급하고 검증하는 도구.
 * 토큰 구조: 헤더.내용(payload).서명(signature)  ← 점(.)으로 구분된 3부분
 */
@Component   // 스프링 빈으로 등록 → 필요한 곳에서 주입받아 사용
public class JwtProvider {

    private final SecretKey key;      // 토큰 서명에 쓰는 비밀키 (서버만 알고 있음 → 위조 방지)
    private final long expirationMs;  // 토큰 유효기간(밀리초)

    // @Value: application.properties의 설정값을 읽어와 주입
    public JwtProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {
        // 문자열 secret을 서명용 키 객체로 변환 (HS256 알고리즘은 32바이트 이상 필요)
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * 토큰 발급: 로그인 성공 시 호출
     * @param subject 토큰에 담을 식별값 (여기서는 회원 이메일 = "이 토큰은 누구 것인지")
     */
    public String createToken(String subject) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs); // 지금 + 유효기간 = 만료 시각
        return Jwts.builder()
                .subject(subject)       // 내용에 이메일 담기
                .issuedAt(now)          // 발급 시각
                .expiration(expiry)     // 만료 시각
                .signWith(key)          // 비밀키로 서명 (이게 있어야 위조 불가)
                .compact();             // 최종 문자열 토큰으로 완성
    }

    /**
     * 토큰 검증 + 내용 추출: 요청이 들어올 때 필터가 호출
     * @return 토큰에 담겼던 이메일 (서명이 위조/만료됐으면 여기서 예외 발생)
     */
    public String getSubject(String token) {
        return Jwts.parser()
                .verifyWith(key)            // 우리 비밀키로 서명이 유효한지 검증
                .build()
                .parseSignedClaims(token)   // 토큰 해석
                .getPayload()
                .getSubject();              // 담겨있던 이메일 꺼내기
    }
}
