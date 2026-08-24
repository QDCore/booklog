package com.booklog.jwt;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT 인증 필터 (문지기).
 * 모든 요청이 컨트롤러에 도달하기 전에 이 필터를 거친다.
 * 헤더의 토큰을 검증하고, 유효하면 "현재 로그인 사용자"를 등록한다.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {  // 요청당 한 번 실행되는 필터

    private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 1) 요청 헤더에서 "Authorization: Bearer eyJ..." 를 꺼낸다
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);   // "Bearer " (7글자) 잘라내고 순수 토큰만
            try {
                // 2) 토큰 검증 + 이메일 추출 (위조/만료면 catch로 감)
                String email = jwtProvider.getSubject(token);
                // 3) "이 요청은 이 이메일 사용자가 보냈다"고 스프링 시큐리티에 등록
                //    principal 자리에 이메일을 넣음 → 컨트롤러에서 @AuthenticationPrincipal로 꺼냄
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(email, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // 토큰이 유효하지 않으면 인증하지 않는다.
                // → 보호된 API라면 이후 단계에서 401로 거부됨
                SecurityContextHolder.clearContext();
            }
        }

        // 4) 다음 필터/컨트롤러로 요청을 넘긴다 (토큰이 없어도 공개 API는 그냥 통과)
        filterChain.doFilter(request, response);
    }
}
