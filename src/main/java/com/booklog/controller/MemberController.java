package com.booklog.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.booklog.dto.LoginRequest;
import com.booklog.dto.LoginResponse;
import com.booklog.dto.MemberResponse;
import com.booklog.dto.MemberSignupRequest;
import com.booklog.entity.Member;
import com.booklog.jwt.JwtProvider;
import com.booklog.service.MemberService;

import jakarta.validation.Valid;

/**
 * 회원 API의 입구. 회원가입과 로그인을 처리한다. (둘 다 로그인 없이 접근 가능한 공개 API)
 */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final JwtProvider jwtProvider;   // 로그인 성공 시 토큰 발급에 사용

    public MemberController(MemberService memberService, JwtProvider jwtProvider) {
        this.memberService = memberService;
        this.jwtProvider = jwtProvider;
    }

    /** 회원가입: POST /api/members/signup */
    @PostMapping("/signup")
    public MemberResponse signup(@Valid @RequestBody MemberSignupRequest request) {
        Member member = memberService.signup(
                request.getEmail(), request.getPassword(), request.getNickname());
        return MemberResponse.from(member);   // 비밀번호를 뺀 응답 DTO
    }

    /** 로그인: POST /api/members/login → 성공 시 JWT 발급 */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Member member = memberService.login(request.getEmail(), request.getPassword()); // 인증(실패 시 401)
        String token = jwtProvider.createToken(member.getEmail());  // 이메일을 담은 토큰 발급
        return new LoginResponse(token);
    }
}
