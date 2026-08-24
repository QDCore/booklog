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

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final JwtProvider jwtProvider;

    public MemberController(MemberService memberService, JwtProvider jwtProvider) {
        this.memberService = memberService;
        this.jwtProvider = jwtProvider;
    }

    @PostMapping("/signup")
    public MemberResponse signup(@Valid @RequestBody MemberSignupRequest request) {
        Member member = memberService.signup(
                request.getEmail(),
                request.getPassword(),
                request.getNickname());
        return MemberResponse.from(member);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Member member = memberService.login(request.getEmail(), request.getPassword());
        String token = jwtProvider.createToken(member.getEmail());
        return new LoginResponse(token);
    }
}
