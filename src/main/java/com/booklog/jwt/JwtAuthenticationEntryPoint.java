package com.booklog.jwt;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 인증이 안 된 상태로 보호된 API에 접근했을 때 실행된다.
 * 스프링 기본 응답(403 등) 대신, 우리 형식의 401 JSON을 직접 돌려주기 위해 만들었다.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);      // 401
        response.setContentType("application/json;charset=UTF-8");    // 한글 깨짐 방지
        response.getWriter().write("{\"status\":401,\"message\":\"인증이 필요합니다.\"}");
    }
}
