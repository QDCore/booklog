package com.booklog.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.booklog.dto.MemberResponse;
import com.booklog.dto.MemberSignupRequest;
import com.booklog.entity.Member;
import com.booklog.service.MemberService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public MemberResponse signup(@Valid @RequestBody MemberSignupRequest request) {
        Member member = memberService.signup(
                request.getEmail(),
                request.getPassword(),
                request.getNickname());
        return MemberResponse.from(member);
    }
}
